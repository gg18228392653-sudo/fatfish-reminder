package com.dayu.xueyetixing;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class UpdatePolicy {
    static final String OWNER = "gg18228392653-sudo";
    static final String REPOSITORY = "fatfish-reminder";
    static final String APK_NAME = "fatfish-reminder.apk";
    static final long MAX_APK_BYTES = 100L * 1024L * 1024L;
    static final String RELEASES_URL = "https://api.github.com/repos/" + OWNER + "/" + REPOSITORY + "/releases/latest";
    private static final Pattern TAG = Pattern.compile("^[vV]?([0-9]+(?:\\.[0-9]+){1,3})(?:[-_]code[-_]?([1-9][0-9]*)|\\+([1-9][0-9]*))$", Pattern.CASE_INSENSITIVE);
    private static final Pattern RANGE = Pattern.compile("^bytes ([0-9]+)-([0-9]+)/([0-9]+)$");

    static final class Asset {
        final String name;
        final String url;
        final long bytes;
        final String digest;

        Asset(String name, String url, long bytes, String digest) {
            this.name = name;
            this.url = url;
            this.bytes = bytes;
            this.digest = digest;
        }
    }

    static final class Release {
        final String tag;
        final String version;
        final int code;
        final String url;
        final String sha;
        final long bytes;
        final String notes;

        Release(String tag, int code, String url, String sha, long bytes, String notes) {
            this.tag = tag;
            this.version = displayVersion(tag);
            this.code = code;
            this.url = url;
            this.sha = sha;
            this.bytes = bytes;
            this.notes = notes;
        }
    }

    interface TextReader {
        String read(String address) throws Exception;
    }

    private UpdatePolicy() {}

    static int parseVersionCode(String tag) {
        if (tag == null) return 0;
        Matcher matcher = TAG.matcher(tag);
        if (!matcher.matches()) return 0;
        try { return Integer.parseInt(matcher.group(2) == null ? matcher.group(3) : matcher.group(2)); }
        catch (NumberFormatException invalid) { return 0; }
    }

    static String displayVersion(String tag) {
        if (tag == null) return "";
        Matcher matcher = TAG.matcher(tag);
        return matcher.matches() ? matcher.group(1) : tag;
    }

    static Release parseRelease(String tag, boolean draft, boolean prerelease, String notes,
                                List<Asset> assets, TextReader checksumReader) throws Exception {
        if (draft || prerelease) throw new SecurityException("发布版本尚未生效");
        if (parseVersionCode(tag) <= 0) throw new SecurityException("发布标签缺少有效 versionCode");
        Asset apk = findAsset(assets, APK_NAME);
        if (apk == null) throw new SecurityException("发布缺少 APK 附件");
        validateAssetAddress(apk.url, tag, APK_NAME);
        if (apk.bytes <= 0 || apk.bytes > MAX_APK_BYTES) throw new SecurityException("发布 APK 大小无效");
        String digest = apk.digest == null ? "" : apk.digest.toLowerCase(Locale.ROOT);
        String sha;
        if (digest.isEmpty()) {
            Asset sums = findAsset(assets, "sha256.txt");
            if (sums == null || sums.bytes <= 0 || sums.bytes > 8192) throw new SecurityException("发布缺少 SHA-256 校验");
            validateAssetAddress(sums.url, tag, "sha256.txt");
            sha = checksum(checksumReader.read(sums.url));
        } else {
            if (!digest.startsWith("sha256:") || !validSha(digest.substring(7))) throw new SecurityException("发布 SHA-256 格式无效");
            sha = digest.substring(7);
        }
        String body = notes == null ? "" : notes;
        if (body.length() > 3000) body = body.substring(0, 3000) + "…";
        Release release = new Release(tag, parseVersionCode(tag), apk.url, sha, apk.bytes, body);
        validateRelease(release);
        return release;
    }

    private static Asset findAsset(List<Asset> assets, String name) {
        if (assets == null) throw new SecurityException("发布附件格式无效");
        Asset found = null;
        for (Asset item : assets) {
            if (item == null) throw new SecurityException("发布附件格式无效");
            if (name.equals(item.name)) {
                if (found != null) throw new SecurityException("发布附件重复");
                found = item;
            }
        }
        return found;
    }

    static String checksum(String contents) {
        if (contents == null || contents.length() > 8192) throw new SecurityException("SHA-256 文件格式无效");
        String found = null;
        Pattern line = Pattern.compile("(?i)^([0-9a-f]{64})[ \\t]+\\*?" + Pattern.quote(APK_NAME) + "[ \\t]*$");
        for (String value : contents.split("\\r?\\n")) {
            Matcher matcher = line.matcher(value);
            if (!matcher.matches()) continue;
            if (found != null) throw new SecurityException("SHA-256 文件含重复 APK");
            found = matcher.group(1).toLowerCase(Locale.ROOT);
        }
        if (found == null) throw new SecurityException("SHA-256 文件缺少 APK 校验");
        return found;
    }

    static boolean validSha(String value) {
        return value != null && value.matches("[0-9a-f]{64}");
    }

    static void validateRelease(Release release) throws Exception {
        if (release == null || release.code <= 0 || release.code != parseVersionCode(release.tag)
                || release.bytes <= 0 || release.bytes > MAX_APK_BYTES || !validSha(release.sha))
            throw new SecurityException("更新信息无效");
        validateAssetAddress(release.url, release.tag, APK_NAME);
    }

    static boolean shouldOfferUpdate(Release release, long installedCode) {
        return release != null && release.code > installedCode;
    }

    static boolean canOpenReleaseApi(String address) {
        try {
            URI uri = new URI(address);
            return secure(uri) && "api.github.com".equalsIgnoreCase(uri.getHost())
                    && ("/repos/" + OWNER + "/" + REPOSITORY + "/releases/latest").equals(uri.getRawPath())
                    && uri.getRawQuery() == null;
        } catch (Exception invalid) { return false; }
    }

    static void validateAssetAddress(String address, String tag, String name) throws Exception {
        URI uri = new URI(address);
        String expected = "/" + OWNER + "/" + REPOSITORY + "/releases/download/" + tag + "/" + name;
        String path = uri.getRawPath();
        if (path != null) path = path.replace("%2B", "+").replace("%2b", "+");
        if (!secure(uri) || !"github.com".equalsIgnoreCase(uri.getHost()) || uri.getRawQuery() != null
                || !expected.equals(path)) throw new SecurityException("发布附件地址无效");
    }

    static void validateDownloadAddress(String address) throws Exception {
        URI uri = new URI(address);
        String host = uri.getHost();
        if (!secure(uri) || !("github.com".equalsIgnoreCase(host) || "release-assets.githubusercontent.com".equalsIgnoreCase(host)))
            throw new SecurityException("更新重定向地址不可信");
        if ("github.com".equalsIgnoreCase(host) && (uri.getRawPath() == null
                || !uri.getRawPath().startsWith("/" + OWNER + "/" + REPOSITORY + "/releases/download/")))
            throw new SecurityException("更新重定向仓库无效");
    }

    private static boolean secure(URI uri) {
        return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getRawUserInfo() == null
                && (uri.getPort() == -1 || uri.getPort() == 443) && uri.getRawFragment() == null;
    }

    static long responseBytes(int status, long offset, long total, String range, long declared) {
        if (offset < 0 || total <= 0 || total > MAX_APK_BYTES || offset >= total) throw new SecurityException("下载范围无效");
        long expected;
        if (status == 200) expected = total;
        else if (status == 206) {
            Matcher matcher = RANGE.matcher(range == null ? "" : range);
            if (!matcher.matches()) throw new SecurityException("下载响应缺少有效范围");
            try {
                long start = Long.parseLong(matcher.group(1));
                long end = Long.parseLong(matcher.group(2));
                long size = Long.parseLong(matcher.group(3));
                if (start != offset || size != total || end < start || end >= total) throw new NumberFormatException();
                expected = end - start + 1;
            } catch (NumberFormatException invalid) { throw new SecurityException("下载响应范围不一致"); }
        } else throw new SecurityException("下载响应状态无效");
        if (declared >= 0 && declared != expected) throw new SecurityException("下载响应大小不一致");
        return expected;
    }

    static boolean validContentUri(String address, String packageName) {
        try {
            URI uri = new URI(address);
            return "content".equals(uri.getScheme()) && (packageName + ".updates").equals(uri.getRawAuthority())
                    && "/apk".equals(uri.getRawPath()) && uri.getRawQuery() == null && uri.getRawFragment() == null;
        } catch (Exception invalid) { return false; }
    }

    static File cachedApk(File cacheDirectory) throws IOException {
        File cache = cacheDirectory.getCanonicalFile();
        File directory = new File(cache, "updates");
        File apk = new File(directory, APK_NAME);
        if (!directory.getCanonicalFile().equals(directory) || !apk.getCanonicalFile().equals(apk))
            throw new SecurityException("更新缓存路径无效");
        return apk;
    }

    static void verifyIdentity(String packageName, String archivePackage, long installedCode, long archiveCode,
                               int expectedCode, String[] installedCerts, String[] archiveCerts) {
        if (packageName == null || !packageName.equals(archivePackage)) throw new SecurityException("更新包包名不匹配");
        if (expectedCode <= 0 || archiveCode != expectedCode || archiveCode <= installedCode)
            throw new SecurityException("更新包 versionCode 与发布不一致");
        if (installedCerts == null || archiveCerts == null || installedCerts.length == 0
                || installedCerts.length != archiveCerts.length) throw new SecurityException("更新包签名无效");
        String[] current = installedCerts.clone();
        String[] next = archiveCerts.clone();
        for (String cert : current) if (!validSha(cert)) throw new SecurityException("已安装签名无效");
        for (String cert : next) if (!validSha(cert)) throw new SecurityException("更新包签名无效");
        Arrays.sort(current);
        Arrays.sort(next);
        for (int i = 0; i < current.length; i++) {
            if (!MessageDigest.isEqual(current[i].getBytes(StandardCharsets.US_ASCII), next[i].getBytes(StandardCharsets.US_ASCII)))
                throw new SecurityException("更新包签名与已安装应用不一致");
        }
    }
}
