from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request


ROOT = Path(__file__).resolve().parents[1]
CERTIFICATE = "91bf04caab5a402797fbfe3f14168d2e6cd79c106908ac8eba428dd8c04684db"
ASSET_NAME = "fatfish-reminder.apk"


def command(*args: str, capture: bool = True) -> str:
    result = subprocess.run(
        list(args), cwd=ROOT, capture_output=capture, text=True,
        encoding="utf-8", errors="replace", check=True,
    )
    return result.stdout.strip() if capture else ""


def credential() -> str:
    token = os.environ.get("GITHUB_TOKEN") or os.environ.get("GH_TOKEN")
    if token:
        return token
    result = subprocess.run(
        ["git", "-c", "credential.interactive=never", "credential", "fill"],
        input="protocol=https\nhost=github.com\nusername=gg18228392653-sudo\n\n",
        cwd=ROOT, capture_output=True, text=True, timeout=15,
        env={**os.environ, "GIT_TERMINAL_PROMPT": "0", "GCM_INTERACTIVE": "never"},
    )
    for line in result.stdout.splitlines():
        if line.startswith("password="):
            return line.split("=", 1)[1]
    raise RuntimeError("GitHub credential unavailable")


class GitHub:
    def __init__(self) -> None:
        self.token = credential()

    def request(self, method: str, url: str, data=None, binary: bool = False):
        if url.startswith("/"):
            url = "https://api.github.com" + url
        if not (url.startswith("https://api.github.com/") or
                url.startswith("https://uploads.github.com/")):
            raise RuntimeError("Unexpected GitHub API host")
        headers = {
            "Authorization": "Bearer " + self.token,
            "Accept": "application/vnd.github+json",
            "X-GitHub-Api-Version": "2022-11-28",
            "User-Agent": "Fatfish-Reminder-Release",
        }
        if binary:
            headers["Content-Type"] = "application/octet-stream"
        elif data is not None:
            headers["Content-Type"] = "application/json"
            data = json.dumps(data, ensure_ascii=False).encode("utf-8")
        req = urllib.request.Request(url, data=data, method=method, headers=headers)
        with urllib.request.urlopen(req, timeout=240 if binary else 30) as response:
            body = response.read()
            return json.loads(body) if body else None


def ensure_repository(api: GitHub, repository: str, create: bool) -> None:
    owner, name = repository.split("/")
    user = api.request("GET", "/user")["login"]
    if owner.lower() != user.lower():
        raise RuntimeError("Release repository owner differs from authenticated user")
    try:
        repo = api.request("GET", "/repos/" + repository)
    except urllib.error.HTTPError as error:
        if error.code != 404 or not create:
            raise
        repo = api.request("POST", "/user/repos", {
            "name": name, "private": False, "auto_init": False,
            "description": "大肥鱼提醒 Android 应用与版本发布",
        })
    if repo["private"]:
        raise RuntimeError("The configured update repository must be public")
    if not repo.get("permissions", {}).get("push"):
        raise RuntimeError("GitHub repository Contents write permission unavailable")
    print("Repository=" + repo["html_url"], flush=True)


def verify_apk(apk: Path, version: dict) -> str:
    sys.path.insert(0, str(ROOT / "security-audit/scripts"))
    from manifest_audit import inspect
    facts = inspect(apk)
    if facts["package"] != "com.dayu.xueyetixing":
        raise RuntimeError("APK package mismatch")
    if facts["versionCode"] != version["versionCode"] or facts["versionName"] != version["versionName"]:
        raise RuntimeError("APK version differs from release.json")
    if facts["application"].get("debuggable"):
        raise RuntimeError("Debuggable APK rejected")
    java = Path(os.environ["JAVA_HOME"]) / "bin/java.exe"
    tools = Path(os.environ.get("FATFISH_TOOLS", ROOT.parents[1] / "grok/tools"))
    result = command(str(java), "-jar", str(tools / "uber-apk-signer.jar"),
                     "--apks", str(apk), "--onlyVerify")
    if CERTIFICATE not in result.lower() or "signature verified" not in result.lower():
        raise RuntimeError("APK release certificate verification failed")
    return facts["sha256"]


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", type=Path, default=ROOT / "ui-refresh/build/release.apk")
    parser.add_argument("--notes-file", type=Path, required=True)
    parser.add_argument("--create-repository", action="store_true")
    parser.add_argument("--push", action="store_true")
    args = parser.parse_args()
    version = json.loads((ROOT / "release.json").read_text(encoding="utf-8"))
    repository = version["repository"]
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", repository):
        raise RuntimeError("Invalid repository name")
    sha = verify_apk(args.apk.resolve(), version)
    if command("git", "status", "--porcelain"):
        raise RuntimeError("Commit source changes before publishing")
    api = GitHub()
    ensure_repository(api, repository, args.create_repository)
    expected = "https://github.com/" + repository + ".git"
    if command("git", "remote", "get-url", "origin") != expected:
        raise RuntimeError("Git origin differs from release repository")
    head = command("git", "rev-parse", "HEAD")
    if args.push:
        command("git", "push", "-u", "origin", "HEAD:main", capture=False)
    remote = command("git", "ls-remote", "origin", "refs/heads/main").split()
    if not remote or remote[0] != head:
        raise RuntimeError("Remote main differs from local HEAD")
    tag = "v{}-code{}".format(version["versionName"], version["versionCode"])
    releases = "/repos/" + repository + "/releases"
    try:
        existing = api.request("GET", releases + "/tags/" + tag)
    except urllib.error.HTTPError as error:
        if error.code != 404:
            raise
        existing = None
    if existing is not None:
        raise RuntimeError("Release tag already exists; preserve the published assets")
    draft = api.request("POST", releases, {
        "tag_name": tag, "target_commitish": head,
        "name": "大肥鱼提醒 " + version["versionName"],
        "body": args.notes_file.read_text(encoding="utf-8"),
        "draft": True, "prerelease": False,
    })
    print("Draft=" + str(draft["id"]), flush=True)
    upload = draft["upload_url"].split("{", 1)[0]
    for name, body in [(ASSET_NAME, args.apk.read_bytes()),
                       ("sha256.txt", (sha + "  " + ASSET_NAME + "\n").encode("ascii"))]:
        asset = api.request("POST", upload + "?name=" + urllib.parse.quote(name), body, binary=True)
        if asset["size"] != len(body):
            raise RuntimeError("Uploaded asset size mismatch")
        digest = asset.get("digest")
        if digest and digest != "sha256:" + hashlib.sha256(body).hexdigest():
            raise RuntimeError("Uploaded asset digest mismatch")
    published = api.request("PATCH", releases + "/" + str(draft["id"]), {"draft": False, "make_latest": "true"})
    latest = api.request("GET", releases + "/latest")
    if latest["id"] != published["id"]:
        raise RuntimeError("GitHub latest release mismatch")
    print("Release=" + published["html_url"])
    print("Tag=" + tag)
    print("Commit=" + head)
    print("SHA256=" + sha)
    print("APK=https://github.com/" + repository + "/releases/download/" + tag + "/" + ASSET_NAME)


if __name__ == "__main__":
    main()
