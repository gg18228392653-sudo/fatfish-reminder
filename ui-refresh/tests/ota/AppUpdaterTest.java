package com.dayu.xueyetixing;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;

public final class AppUpdaterTest {
    private static int checks;
    private static final String TAG = "v1.4-code34";
    private static final String SHA = repeat('a', 64);
    private static final String OTHER_SHA = repeat('b', 64);
    private static final String PREFIX = "https://github.com/gg18228392653-sudo/fatfish-reminder/releases/download/";
    private static final String URL = PREFIX + TAG + "/fatfish-reminder.apk";

    public static void main(String[] args) throws Exception {
        versions();
        releases();
        addresses();
        ranges();
        identities();
        provider();
        System.out.println("AppUpdaterTest PASS " + checks + " checks");
    }

    private static void versions() throws Exception {
        eq(UpdatePolicy.parseVersionCode("v1.3-code33"), 33);
        eq(UpdatePolicy.displayVersion("v1.3-code33"), "1.3");
        eq(UpdatePolicy.parseVersionCode("v1.9.2+14"), 14);
        eq(UpdatePolicy.parseVersionCode("1.4+34"), 34);
        eq(UpdatePolicy.parseVersionCode("v1.4-code0"), 0);
        eq(UpdatePolicy.parseVersionCode("v1.4-code999999999999"), 0);
        eq(UpdatePolicy.parseVersionCode("v1.4-code34-untrusted"), 0);
        eq(UpdatePolicy.parseVersionCode("release-latest"), 0);
        eq(UpdatePolicy.parseVersionCode(null), 0);
        yes(UpdatePolicy.canOpenReleaseApi(UpdatePolicy.RELEASES_URL));
        yes(!UpdatePolicy.canOpenReleaseApi(UpdatePolicy.RELEASES_URL + "?redirect=https://evil.example"));
        yes(!UpdatePolicy.canOpenReleaseApi("https://api.github.com/repos/other/fatfish-reminder/releases/latest"));
        yes(!UpdatePolicy.canOpenReleaseApi(UpdatePolicy.RELEASES_URL.replace("https:", "http:")));
        yes(!UpdatePolicy.canOpenReleaseApi("https://api.github.com.evil.example/repos/gg18228392653-sudo/fatfish-reminder/releases/latest"));
        UpdatePolicy.Release parsed = release();
        yes(UpdatePolicy.shouldOfferUpdate(parsed, 33));
        yes(!UpdatePolicy.shouldOfferUpdate(parsed, 34));
        yes(!UpdatePolicy.shouldOfferUpdate(parsed, 35));
    }

    private static UpdatePolicy.Release release() throws Exception {
        return UpdatePolicy.parseRelease(TAG, false, false, "课程显示更新", Collections.singletonList(
                new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 24576, "sha256:" + SHA)),
                ignored -> { throw new AssertionError("unexpected checksum fetch"); });
    }

    private static void releases() throws Exception {
        UpdatePolicy.Release parsed = release();
        eq(parsed.code, 34);
        eq(parsed.version, "1.4");
        eq(parsed.bytes, 24576L);
        eq(parsed.sha, SHA);
        eq(parsed.notes, "课程显示更新");
        yes(!UpdatePolicy.shouldOfferUpdate(null, 33));
        UpdatePolicy.Asset apk = new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 24576, "sha256:" + SHA);
        fails(() -> UpdatePolicy.parseRelease(TAG, true, false, "", Collections.singletonList(apk), null));
        fails(() -> UpdatePolicy.parseRelease(TAG, false, true, "", Collections.singletonList(apk), null));
        fails(() -> UpdatePolicy.parseRelease("broken", false, false, "", Collections.singletonList(apk), null));
        fails(() -> UpdatePolicy.parseRelease(TAG, false, false, "", Collections.emptyList(), null));
        fails(() -> UpdatePolicy.parseRelease(TAG, false, false, "", Arrays.asList(apk, apk), null));
        fails(() -> metadata(new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 0, "sha256:" + SHA)));
        fails(() -> metadata(new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, UpdatePolicy.MAX_APK_BYTES + 1, "sha256:" + SHA)));
        fails(() -> metadata(new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 1, "sha256:abc")));
        fails(() -> metadata(new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 1, "sha512:" + SHA)));
        fails(() -> metadata(new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 1, "")));
        UpdatePolicy.Release withSums = UpdatePolicy.parseRelease(TAG, false, false, "", Arrays.asList(
                new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 1, ""),
                new UpdatePolicy.Asset("sha256.txt", PREFIX + TAG + "/sha256.txt", 90, "")),
                address -> SHA + "  fatfish-reminder.apk\n");
        eq(withSums.sha, SHA);
        fails(() -> UpdatePolicy.parseRelease(TAG, false, false, "", Arrays.asList(
                new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 1, ""),
                new UpdatePolicy.Asset("sha256.txt", "https://example.org/sha256.txt", 90, "")), ignored -> SHA));
        fails(() -> UpdatePolicy.parseRelease(TAG, false, false, "", Arrays.asList(
                new UpdatePolicy.Asset(UpdatePolicy.APK_NAME, URL, 1, ""),
                new UpdatePolicy.Asset("sha256.txt", PREFIX + TAG + "/sha256.txt", 90, "")),
                ignored -> { throw new IOException("network failure"); }));
        eq(UpdatePolicy.checksum(SHA + " *fatfish-reminder.apk\r\n"), SHA);
        fails(() -> UpdatePolicy.checksum(SHA + "  other.apk"));
        fails(() -> UpdatePolicy.checksum(SHA + " fatfish-reminder.apk\n" + SHA + " fatfish-reminder.apk"));
        fails(() -> UpdatePolicy.validateRelease(new UpdatePolicy.Release(TAG, 35, URL, SHA, 1, "")));
        fails(() -> UpdatePolicy.validateRelease(new UpdatePolicy.Release(TAG, 34, URL, "bad", 1, "")));
    }

    private static void metadata(UpdatePolicy.Asset asset) throws Exception {
        UpdatePolicy.parseRelease(TAG, false, false, "", Collections.singletonList(asset), null);
    }

    private static void addresses() throws Exception {
        UpdatePolicy.validateAssetAddress(URL, TAG, UpdatePolicy.APK_NAME);
        checks++;
        UpdatePolicy.validateAssetAddress(PREFIX + "v1.9.2%2B14/fatfish-reminder.apk", "v1.9.2+14", UpdatePolicy.APK_NAME);
        checks++;
        for (String address : new String[]{URL.replace("https:", "http:"), URL.replace("github.com", "github.com.evil.example"),
                URL.replace("fatfish-reminder/releases", "other/releases"), URL.replace(TAG, "v1.5-code35"),
                URL + "?download=1", URL + "#fragment", URL.replace("github.com", "user@github.com"),
                URL.replace("github.com", "github.com:444"), URL.replace("/fatfish-reminder.apk", "/%66atfish-reminder.apk")}) {
            fails(() -> UpdatePolicy.validateAssetAddress(address, TAG, UpdatePolicy.APK_NAME));
        }
        UpdatePolicy.validateDownloadAddress(URL);
        checks++;
        UpdatePolicy.validateDownloadAddress("https://release-assets.githubusercontent.com/github-production-release-asset/file?sig=redacted");
        checks++;
        fails(() -> UpdatePolicy.validateDownloadAddress("https://evil.githubusercontent.com/file"));
        fails(() -> UpdatePolicy.validateDownloadAddress("https://release-assets.githubusercontent.com.evil.example/file"));
        fails(() -> UpdatePolicy.validateDownloadAddress("http://release-assets.githubusercontent.com/file"));
        fails(() -> UpdatePolicy.validateDownloadAddress("https://github.com/other/repo/file"));
    }

    private static void ranges() throws Exception {
        eq(UpdatePolicy.responseBytes(200, 0, 100, null, 100), 100L);
        eq(UpdatePolicy.responseBytes(200, 20, 100, null, 100), 100L);
        eq(UpdatePolicy.responseBytes(206, 20, 100, "bytes 20-99/100", 80), 80L);
        eq(UpdatePolicy.responseBytes(206, 20, 100, "bytes 20-59/100", -1), 40L);
        fails(() -> UpdatePolicy.responseBytes(206, 20, 100, null, 80));
        fails(() -> UpdatePolicy.responseBytes(206, 20, 100, "bytes 0-79/100", 80));
        fails(() -> UpdatePolicy.responseBytes(206, 20, 100, "bytes 20-99/101", 80));
        fails(() -> UpdatePolicy.responseBytes(206, 20, 100, "bytes 20-100/100", 81));
        fails(() -> UpdatePolicy.responseBytes(206, 20, 100, "bytes 20-99/100", 100));
        fails(() -> UpdatePolicy.responseBytes(200, 0, 100, null, 101));
        fails(() -> UpdatePolicy.responseBytes(200, 100, 100, null, 100));
        fails(() -> UpdatePolicy.responseBytes(404, 0, 100, null, 100));
    }

    private static void identities() throws Exception {
        UpdatePolicy.verifyIdentity("com.dayu.xueyetixing", "com.dayu.xueyetixing", 33, 34, 34,
                new String[]{SHA}, new String[]{SHA});
        checks++;
        UpdatePolicy.verifyIdentity("app", "app", 33, 34, 34, new String[]{SHA, OTHER_SHA}, new String[]{OTHER_SHA, SHA});
        checks++;
        fails(() -> UpdatePolicy.verifyIdentity("app", "wrong.package", 33, 34, 34, new String[]{SHA}, new String[]{SHA}));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 34, 34, 34, new String[]{SHA}, new String[]{SHA}));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 35, 34, 34, new String[]{SHA}, new String[]{SHA}));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 33, 35, 34, new String[]{SHA}, new String[]{SHA}));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 33, 34, 0, new String[]{SHA}, new String[]{SHA}));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 33, 34, 34, new String[]{SHA}, new String[]{OTHER_SHA}));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 33, 34, 34, new String[]{SHA}, new String[0]));
        fails(() -> UpdatePolicy.verifyIdentity("app", "app", 33, 34, 34, null, new String[]{SHA}));
    }

    private static void provider() throws Exception {
        String valid = "content://com.dayu.xueyetixing.updates/apk";
        yes(UpdatePolicy.validContentUri(valid, "com.dayu.xueyetixing"));
        for (String address : new String[]{valid + "/extra", valid + "?path=../../secret", valid + "#fragment",
                valid.replace("/apk", "/../apk"), valid.replace("/apk", "/%61pk"),
                valid.replace("xueyetixing.updates", "other.updates"), valid.replace("content:", "file:")}) {
            yes(!UpdatePolicy.validContentUri(address, "com.dayu.xueyetixing"));
        }
        File root = Files.createTempDirectory("fatfish-update-policy-").toFile();
        try {
            eq(UpdatePolicy.cachedApk(root), new File(new File(root.getCanonicalFile(), "updates"), UpdatePolicy.APK_NAME));
        } finally {
            yes(root.delete());
        }
    }

    private static String repeat(char value, int count) {
        char[] result = new char[count];
        Arrays.fill(result, value);
        return new String(result);
    }

    private static void eq(Object actual, Object expected) {
        checks++;
        if (!expected.equals(actual)) throw new AssertionError("expected " + expected + ", got " + actual);
    }

    private static void yes(boolean value) {
        checks++;
        if (!value) throw new AssertionError("condition false");
    }

    private static void fails(Check action) throws Exception {
        checks++;
        try { action.run(); } catch (Exception expected) { return; }
        throw new AssertionError("expected rejection");
    }

    private interface Check { void run() throws Exception; }
}
