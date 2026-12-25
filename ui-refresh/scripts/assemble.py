from pathlib import Path
import argparse
from datetime import datetime, timezone
import os
import zipfile
from build_config import BUILD_ROOT, WORK_ROOT, WORKSPACE, release_config, source_apk
from manifest_patch import patch_manifest

work = WORK_ROOT
workspace = WORKSPACE


parser = argparse.ArgumentParser()
parser.add_argument('--base-apk', default=os.environ.get('BASE_APK'))
parser.add_argument('--version-name', default=os.environ.get('VERSION_NAME'))
parser.add_argument('--version-code', type=int, default=os.environ.get('VERSION_CODE'))
args = parser.parse_args()
config = release_config()
source = source_apk(args.base_apk)
version_name = args.version_name or config.get('versionName', '1.4')
version_code = args.version_code if args.version_code is not None else int(config.get('versionCode', 34))

with zipfile.ZipFile(source) as archive:
    manifest = patch_manifest(archive.read('AndroidManifest.xml'), version_name, version_code)
    replaces = {
        'AndroidManifest.xml': manifest,
        'classes3.dex': (BUILD_ROOT / 'classes3-new.dex').read_bytes(),
        'classes5.dex': (BUILD_ROOT / 'dex/classes.dex').read_bytes(),
        'assets/brand/fatfish-portrait.jpg': (work / 'decoded/assets/brand/fatfish-portrait.jpg').read_bytes(),
    }
    for name in ('hainanu-timetable.js', 'hainanu-export.js'):
        replaces['assets/' + name] = (work / 'patch/assets' / name).read_bytes()
    for name in ('COPYING.LESSER', 'NOTICE.txt'):
        replaces['assets/licenses/jexcelapi/' + name] = (work / 'patch/third-party/jexcelapi' / name).read_bytes()
    timestamp = datetime.fromtimestamp(int(os.environ.get('SOURCE_DATE_EPOCH', '946684800')), timezone.utc)
    zip_timestamp = (max(1980, timestamp.year), timestamp.month, timestamp.day, timestamp.hour, timestamp.minute, timestamp.second)
    with zipfile.ZipFile(BUILD_ROOT / 'unsigned.apk', 'w') as out:
        for entry in archive.infolist():
            if entry.filename.startswith('META-INF/') and entry.filename.upper().endswith(('.SF', '.RSA', '.DSA', '.EC', '.MF')):
                continue
            out.writestr(entry, replaces.pop(entry.filename, archive.read(entry.filename)))
        for name, data in replaces.items():
            entry = zipfile.ZipInfo(name, date_time=zip_timestamp)
            entry.compress_type = zipfile.ZIP_DEFLATED
            entry.external_attr = 0o100644 << 16
            out.writestr(entry, data)

signer_jar = Path(os.environ.get('UBER_APK_SIGNER_JAR', workspace / 'grok/tools/uber-apk-signer.jar'))
with zipfile.ZipFile(signer_jar) as archive:
    for name in ('win-zipalign_33_0_2.exe', 'binary-lib/windows-33_0_2/libwinpthread-1.dll'):
        (BUILD_ROOT / Path(name).name).write_bytes(archive.read(name))
print('APK assembled; versionName=' + str(version_name) + ' versionCode=' + str(version_code))
