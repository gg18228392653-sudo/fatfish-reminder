package com.dayu.xueyetixing;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.Signature;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AppUpdater {
    static final String OWNER = UpdatePolicy.OWNER;
    static final String REPOSITORY = UpdatePolicy.REPOSITORY;
    static final String APK_NAME = UpdatePolicy.APK_NAME;
    static final String RELEASES_URL = "https://" + OWNER + ".github.io/" + REPOSITORY + "/latest.json";
    static final String ACTION_SHOW_UPDATE = "com.dayu.xueyetixing.UPDATE_AVAILABLE";
    static final String ACTION_INSTALL_UPDATE = "com.dayu.xueyetixing.INSTALL_UPDATE";
    private static final String PREFS = "app_updates";
    private static final String PENDING_CODE = "install_pending_code";
    private static final String PENDING_SHA = "install_pending_sha256";
    private static final String PENDING_BYTES = "install_pending_bytes";
    private static final String AWAIT_PERMISSION = "install_after_permission";
    private static final String LAST_CHECK = "last_check";
    private static final String LAST_ERROR = "last_error";
    private static final String CHANNEL = "app_update_channel";
    private static final int JOB_ID = 7319;
    private static final int NOTICE_UPDATE = 7319;
    private static final int NOTICE_READY = 7320;
    private static final int CONNECT_TIMEOUT = 12000;
    private static final int READ_TIMEOUT = 20000;
    private static final long DOWNLOAD_TIMEOUT = 15L * 60L * 1000L;
    private static final long DAY = 24L * 60L * 60L * 1000L;
    private static final long CHECK_INTERVAL = 6L * 60L * 60L * 1000L;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean DOWNLOADING = new AtomicBoolean();
    private static final AtomicBoolean INSTALLING = new AtomicBoolean();
    private static final List<Callback> CHECK_CALLBACKS = new ArrayList<>();
    private static boolean checking;
    private static boolean manualChecking;
    private static boolean lifecycleRegistered;
    private static WeakReference<Activity> foreground = new WeakReference<>(null);
    private static WeakReference<Dialog> visiblePrompt = new WeakReference<>(null);

    interface Callback {
        void complete(UpdatePolicy.Release release, String error);
    }

    static boolean canOpenReleaseApi(String address) {
        return UpdatePolicy.canOpenReleaseApi(address);
    }

    private AppUpdater() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String versionLabel(Context context) {
        String version = "1.4";
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception ignored) {}
        return "当前 " + version + (prefs(context).getInt(PENDING_CODE, 0) > currentVersionCode(context) ? " · 更新已下载" : "");
    }

    public static void scheduleDailyCheck(Context context) {
        Context app = context.getApplicationContext();
        try {
            JobScheduler scheduler = (JobScheduler) app.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null || scheduler.getPendingJob(JOB_ID) != null) return;
            scheduler.schedule(new JobInfo.Builder(JOB_ID, new ComponentName(app, CheckJob.class))
                    .setPeriodic(DAY).setPersisted(true)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build());
        } catch (RuntimeException ignored) {}
    }

    public static void onResume(Activity activity) {
        registerLifecycle(activity.getApplication());
        foreground = new WeakReference<>(activity);
        scheduleDailyCheck(activity);
        if (handleIntent(activity, activity.getIntent())) return;
        SharedPreferences state = prefs(activity);
        int pendingCode = state.getInt(PENDING_CODE, 0);
        if (pendingCode > 0 && pendingCode <= currentVersionCode(activity)) {
            clearPending(activity);
            cancelNotice(activity, NOTICE_READY);
        } else if (state.getBoolean(AWAIT_PERMISSION, false) && canInstall(activity)) {
            state.edit().putBoolean(AWAIT_PERMISSION, false).apply();
            installPending(activity);
            return;
        }
        long now = System.currentTimeMillis();
        long last = state.getLong(LAST_CHECK, 0);
        if (last <= 0 || now < last || now - last >= CHECK_INTERVAL) startCheck(activity, false);
        else offerRelease(activity, knownRelease(activity), false);
    }

    public static boolean handleIntent(Activity activity, Intent intent) {
        if (intent == null) return false;
        String action = intent.getAction();
        if (!ACTION_SHOW_UPDATE.equals(action) && !ACTION_INSTALL_UPDATE.equals(action)) return false;
        if (!usable(activity)) return true;
        intent.setAction(null);
        if (ACTION_INSTALL_UPDATE.equals(action)) installPending(activity);
        else startCheck(activity, true);
        return true;
    }

    private static void registerLifecycle(Application application) {
        if (lifecycleRegistered) return;
        lifecycleRegistered = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) {
                foreground = new WeakReference<>(activity);
            }
            @Override public void onActivityPaused(Activity activity) { clearForeground(activity); }
            @Override public void onActivityDestroyed(Activity activity) { clearForeground(activity); }
            @Override public void onActivityCreated(Activity activity, Bundle state) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        });
    }

    private static void clearForeground(Activity activity) {
        if (foreground.get() == activity) foreground.clear();
    }

    static Activity findActivity(Context context) {
        Set<Context> seen = Collections.newSetFromMap(new IdentityHashMap<Context, Boolean>());
        while (context != null && seen.add(context)) {
            if (context instanceof Activity) return (Activity) context;
            context = context instanceof ContextWrapper ? ((ContextWrapper) context).getBaseContext() : null;
        }
        return null;
    }

    private static boolean usable(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed()
                && foreground.get() == activity;
    }

    public static void checkManually(Context context) {
        Activity activity = findActivity(context);
        if (!usable(activity)) return;
        if (prefs(activity).getInt(PENDING_CODE, 0) > currentVersionCode(activity)) {
            new AlertDialog.Builder(activity).setTitle("更新已下载")
                    .setMessage("安装更新后保留现有课表、待办和设置。")
                    .setNegativeButton("稍后", null)
                    .setNeutralButton("检查新版本", (dialog, which) -> startCheck(activity, true))
                    .setPositiveButton("安装更新", (dialog, which) -> installPending(activity)).show();
            return;
        }
        startCheck(activity, true);
    }

    private static void startCheck(Activity activity, boolean manual) {
        Context app = activity.getApplicationContext();
        WeakReference<Activity> target = new WeakReference<>(activity);
        if (manual && manualChecking) return;
        if (manual) manualChecking = true;
        if (manual && usable(activity)) Toast.makeText(activity, "正在检查更新…", Toast.LENGTH_SHORT).show();
        check(app, (release, error) -> {
            if (manual) manualChecking = false;
            Activity current = target.get();
            if (error != null) {
                if (manual) showMessage(current, "检查更新失败", error);
                return;
            }
            if (!UpdatePolicy.shouldOfferUpdate(release, currentVersionCode(app))) {
                cancelNotice(app, NOTICE_UPDATE);
                if (manual) showMessage(current, "检查更新", "当前已是最新版本");
                return;
            }
            notifyAvailable(app, release);
            offerRelease(current, release, manual);
        });
    }

    private static void offerRelease(Activity activity, UpdatePolicy.Release release, boolean manual) {
        if (!usable(activity) || !UpdatePolicy.shouldOfferUpdate(release, currentVersionCode(activity))) return;
        if (!manual && prefs(activity).getInt(PENDING_CODE, 0) >= release.code) return;
        long now = System.currentTimeMillis();
        long prompted = prefs(activity).getLong("last_prompt_time", 0);
        boolean recentlyPrompted = prefs(activity).getInt("last_prompt_code", 0) == release.code
                && now >= prompted && now - prompted < CHECK_INTERVAL;
        if (manual || !recentlyPrompted) showRelease(activity, release);
    }

    private static UpdatePolicy.Release knownRelease(Context context) {
        SharedPreferences state = prefs(context);
        long age = System.currentTimeMillis() - state.getLong("known_at", 0);
        if (age < 0 || age > 7 * DAY) return null;
        try {
            UpdatePolicy.Release release = new UpdatePolicy.Release(state.getString("known_tag", ""),
                    state.getInt("known_code", 0), state.getString("known_url", ""),
                    state.getString("known_sha", ""), state.getLong("known_bytes", 0), state.getString("known_notes", ""));
            UpdatePolicy.validateRelease(release);
            return release;
        } catch (Exception invalid) { return null; }
    }

    static void check(Context context, Callback callback) {
        Context app = context.getApplicationContext();
        synchronized (CHECK_CALLBACKS) {
            CHECK_CALLBACKS.add(callback);
            if (checking) return;
            checking = true;
        }
        prefs(app).edit().putLong(LAST_CHECK, System.currentTimeMillis()).apply();
        IO.execute(() -> {
            UpdatePolicy.Release release = null;
            String error = null;
            try {
                release = parseRelease(new JSONObject(getText(RELEASES_URL, 1024 * 1024, true)));
            } catch (Exception failure) {
                error = message(failure);
                if (failure instanceof java.io.FileNotFoundException) error = "暂无可用发布，请稍后再试。";
            }
            UpdatePolicy.Release result = release;
            String failure = error;
            SharedPreferences.Editor state = prefs(app).edit().putString(LAST_ERROR, error == null ? "" : error);
            if (release != null) state.putString("known_tag", release.tag).putInt("known_code", release.code)
                    .putString("known_url", release.url).putString("known_sha", release.sha).putLong("known_bytes", release.bytes)
                    .putString("known_notes", release.notes).putLong("known_at", System.currentTimeMillis());
            state.apply();
            MAIN.post(() -> {
                List<Callback> callbacks;
                synchronized (CHECK_CALLBACKS) {
                    callbacks = new ArrayList<>(CHECK_CALLBACKS);
                    CHECK_CALLBACKS.clear();
                    checking = false;
                }
                for (Callback pending : callbacks) pending.complete(result, failure);
            });
        });
    }

    static UpdatePolicy.Release parseRelease(JSONObject json) throws Exception {
        if (!(json.opt("tag_name") instanceof String) || !(json.opt("draft") instanceof Boolean)
                || !(json.opt("prerelease") instanceof Boolean)) throw new IOException("发布信息格式无效");
        JSONArray items = json.optJSONArray("assets");
        if (items == null) throw new IOException("发布附件格式无效");
        List<UpdatePolicy.Asset> assets = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) throw new IOException("发布附件格式无效");
            Object size = item.opt("size");
            long bytes = size instanceof Number ? ((Number) size).longValue() : -1;
            if (size instanceof Number && ((Number) size).doubleValue() != (double) bytes) bytes = -1;
            assets.add(new UpdatePolicy.Asset(item.optString("name", ""), item.optString("browser_download_url", ""),
                    bytes, item.isNull("digest") ? "" : item.optString("digest", "")));
        }
        return UpdatePolicy.parseRelease(json.getString("tag_name"), json.getBoolean("draft"),
                json.getBoolean("prerelease"), json.optString("body", ""), assets,
                address -> getText(address, 8192, false));
    }

    private static void showRelease(Activity activity, UpdatePolicy.Release release) {
        if (!usable(activity)) return;
        Dialog previous = visiblePrompt.get();
        if (previous != null && previous.isShowing()) return;
        prefs(activity).edit().putInt("last_prompt_code", release.code)
                .putLong("last_prompt_time", System.currentTimeMillis()).apply();
        String notes = release.notes.isEmpty() ? "此版本包含应用更新。" : release.notes;
        Dialog dialog = new AlertDialog.Builder(activity).setTitle("发现新版本 " + release.version)
                .setMessage("版本 " + release.version + "（" + release.code + "）\n\n" + notes)
                .setNegativeButton("稍后", null)
                .setPositiveButton("下载并安装", (dismissed, which) -> downloadAndInstall(activity, release)).show();
        visiblePrompt = new WeakReference<>(dialog);
    }

    private static void showMessage(Activity activity, String title, String text) {
        if (usable(activity)) new AlertDialog.Builder(activity).setTitle(title).setMessage(text)
                .setPositiveButton("关闭", null).show();
    }

    private static void downloadAndInstall(Activity activity, UpdatePolicy.Release release) {
        if (!usable(activity)) return;
        if (INSTALLING.get()) return;
        if (!DOWNLOADING.compareAndSet(false, true)) {
            Toast.makeText(activity, "更新正在下载", Toast.LENGTH_SHORT).show();
            return;
        }
        Context app = activity.getApplicationContext();
        WeakReference<Activity> target = new WeakReference<>(activity);
        Toast.makeText(activity, "正在下载更新，请稍候…", Toast.LENGTH_LONG).show();
        IO.execute(() -> {
            String error = null;
            try {
                UpdatePolicy.validateRelease(release);
                if (!UpdatePolicy.shouldOfferUpdate(release, currentVersionCode(app))) throw new IOException("当前已是最新版本");
                File apk = download(app, release);
                verifyDownloadedPackage(app, apk, release.code, release.sha, release.bytes);
                if (!prefs(app).edit().putInt(PENDING_CODE, release.code).putString(PENDING_SHA, release.sha)
                        .putLong(PENDING_BYTES, release.bytes).putBoolean(AWAIT_PERMISSION, false).commit())
                    throw new IOException("更新安装状态保存失败");
                notifyReady(app, release);
            } catch (Exception failure) {
                error = message(failure);
                prefs(app).edit().putString(LAST_ERROR, error).apply();
            } finally {
                DOWNLOADING.set(false);
            }
            String failure = error;
            MAIN.post(() -> {
                Activity current = target.get();
                if (failure != null) showMessage(current, "下载更新失败", failure);
                else if (usable(current)) installPending(current);
            });
        });
    }

    static File download(Context context, UpdatePolicy.Release release) throws Exception {
        UpdatePolicy.validateRelease(release);
        File completed = UpdatePolicy.cachedApk(context.getCacheDir());
        File directory = completed.getParentFile();
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("更新缓存创建失败");
        completed = UpdatePolicy.cachedApk(context.getCacheDir());
        if (completed.isFile() && completed.length() == release.bytes && hash(completed).equals(release.sha)) return completed;
        File temporary = new File(directory, APK_NAME + ".part");
        if (!temporary.getCanonicalFile().equals(temporary.getAbsoluteFile())) throw new SecurityException("更新缓存路径无效");
        SharedPreferences state = prefs(context);
        String identity = release.code + ":" + release.bytes + ":" + release.sha;
        if (!identity.equals(state.getString("partial_identity", "")) || temporary.length() > release.bytes) deleteFile(temporary);
        if (!state.edit().putString("partial_identity", identity).commit()) throw new IOException("下载状态保存失败");
        long deadline = SystemClock.elapsedRealtime() + DOWNLOAD_TIMEOUT;
        IOException lastFailure = null;
        for (int attempt = 0; attempt < 6 && temporary.length() < release.bytes; attempt++) {
            if (SystemClock.elapsedRealtime() >= deadline) throw new IOException("更新下载超时，请重试。");
            if (attempt > 0) Thread.sleep(400L * attempt);
            long offset = temporary.length();
            HttpURLConnection connection = null;
            try {
                connection = openDownload(release.url, offset);
                int status = connection.getResponseCode();
                if (status == 416) {
                    deleteFile(temporary);
                    continue;
                }
                boolean partial = status == HttpURLConnection.HTTP_PARTIAL;
                if (status != HttpURLConnection.HTTP_OK && !partial) throw new IOException("APK 下载 HTTP " + status);
                long received = partial ? offset : 0;
                long expectedResponse = UpdatePolicy.responseBytes(status, offset, release.bytes,
                        connection.getHeaderField("Content-Range"), connection.getContentLengthLong());
                long responseBytes = 0;
                try (InputStream input = connection.getInputStream(); FileOutputStream output = new FileOutputStream(temporary, partial)) {
                    byte[] buffer = new byte[32768];
                    for (int count; (count = input.read(buffer)) != -1;) {
                        if (SystemClock.elapsedRealtime() >= deadline) throw new IOException("更新下载超时，请重试。");
                        received += count;
                        responseBytes += count;
                        if (received > release.bytes || responseBytes > expectedResponse) throw new SecurityException("下载大小超出发布信息");
                        output.write(buffer, 0, count);
                    }
                    output.getFD().sync();
                }
                if (responseBytes != expectedResponse) throw new IOException("更新下载提前结束");
            } catch (SecurityException invalid) {
                deleteFile(temporary);
                throw invalid;
            } catch (IllegalArgumentException invalid) {
                deleteFile(temporary);
                throw invalid;
            } catch (IOException retryable) {
                lastFailure = retryable;
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        if (!temporary.isFile() || temporary.length() != release.bytes)
            throw new IOException("更新下载未完成，请重试" + (lastFailure == null ? "" : "（" + message(lastFailure) + "）"));
        if (!hash(temporary).equals(release.sha)) {
            deleteFile(temporary);
            throw new SecurityException("APK SHA-256 校验失败");
        }
        try {
            verifyDownloadedPackage(context, temporary, release.code, release.sha, release.bytes);
        } catch (Exception invalid) {
            deleteFile(temporary);
            throw invalid;
        }
        deleteFile(completed);
        if (!temporary.renameTo(completed)) throw new IOException("更新文件保存失败");
        return completed;
    }

    private static void deleteFile(File file) throws IOException {
        if (file.exists() && !file.delete()) throw new IOException("旧更新缓存清理失败");
    }

    static HttpURLConnection openDownload(String address, long offset) throws Exception {
        URL current = new URL(address);
        for (int redirects = 0; redirects <= 5; redirects++) {
            UpdatePolicy.validateDownloadAddress(current.toExternalForm());
            HttpURLConnection connection = (HttpURLConnection) current.openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setRequestProperty("User-Agent", "Fatfish-Reminder-Android");
            connection.setRequestProperty("Accept", "application/octet-stream");
            connection.setRequestProperty("Accept-Encoding", "identity");
            if (offset > 0) connection.setRequestProperty("Range", "bytes=" + offset + "-");
            try {
                int status = connection.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String location = connection.getHeaderField("Location");
                    connection.disconnect();
                    if (location == null || redirects == 5) throw new IOException("更新下载重定向无效");
                    current = new URL(current, location);
                    continue;
                }
                return connection;
            } catch (Exception failure) {
                connection.disconnect();
                throw failure;
            }
        }
        throw new IOException("更新下载重定向过多");
    }

    private static String getText(String address, int limit, boolean api) throws Exception {
        HttpURLConnection connection;
        if (api) {
            if (!canOpenReleaseApi(address))
                throw new SecurityException("发布接口地址无效");
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
            connection.setRequestProperty("User-Agent", "Fatfish-Reminder-Android");
        } else connection = openDownload(address, 0);
        try {
            int status = connection.getResponseCode();
            if (api && status == 404) throw new IOException("暂无可用发布，请稍后再试。");
            if (status != HttpURLConnection.HTTP_OK) throw new IOException("GitHub HTTP " + status);
            if (connection.getContentLengthLong() > limit) throw new IOException("更新响应超过大小限制");
            try (InputStream input = connection.getInputStream(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int total = 0;
                for (int count; (count = input.read(buffer)) != -1;) {
                    total += count;
                    if (total > limit) throw new IOException("更新响应超过大小限制");
                    output.write(buffer, 0, count);
                }
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static long currentVersionCode(Context context) {
        try { return versionCode(context.getPackageManager().getPackageInfo(context.getPackageName(), 0)); }
        catch (Exception ignored) { return 0; }
    }

    private static long versionCode(PackageInfo info) {
        return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
    }

    static void verifyDownloadedPackage(Context context, File file, int expectedCode, String expectedSha, long bytes) throws Exception {
        if (!UpdatePolicy.validSha(expectedSha) || bytes <= 0 || bytes > UpdatePolicy.MAX_APK_BYTES
                || !file.isFile() || file.length() != bytes || !hash(file).equals(expectedSha))
            throw new SecurityException("APK 大小或 SHA-256 校验失败");
        PackageManager manager = context.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28 ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
        PackageInfo archive = manager.getPackageArchiveInfo(file.getAbsolutePath(), flags);
        PackageInfo installed = manager.getPackageInfo(context.getPackageName(), flags);
        if (archive == null || installed == null) throw new SecurityException("更新包无法解析");
        UpdatePolicy.verifyIdentity(context.getPackageName(), archive.packageName, versionCode(installed),
                versionCode(archive), expectedCode, certificates(installed), certificates(archive));
    }

    private static String[] certificates(PackageInfo info) throws Exception {
        Signature[] signatures = Build.VERSION.SDK_INT >= 28
                ? (info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners()) : info.signatures;
        if (signatures == null) return new String[0];
        String[] result = new String[signatures.length];
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        for (int i = 0; i < signatures.length; i++) result[i] = hex(digest.digest(signatures[i].toByteArray()));
        return result;
    }

    private static String hash(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[32768];
            for (int count; (count = input.read(buffer)) != -1;) digest.update(buffer, 0, count);
        }
        return hex(digest.digest());
    }

    private static String hex(byte[] bytes) {
        char[] alphabet = "0123456789abcdef".toCharArray();
        char[] result = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            result[i * 2] = alphabet[(bytes[i] & 255) >>> 4];
            result[i * 2 + 1] = alphabet[bytes[i] & 15];
        }
        return new String(result);
    }

    private static boolean canInstall(Context context) {
        return Build.VERSION.SDK_INT < 26 || context.getPackageManager().canRequestPackageInstalls();
    }

    private static void installPending(Activity activity) {
        if (DOWNLOADING.get()) {
            if (usable(activity)) Toast.makeText(activity, "更新正在下载", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!usable(activity) || !INSTALLING.compareAndSet(false, true)) return;
        Context app = activity.getApplicationContext();
        WeakReference<Activity> target = new WeakReference<>(activity);
        IO.execute(() -> {
            String error = null;
            try {
                SharedPreferences state = prefs(app);
                int code = state.getInt(PENDING_CODE, 0);
                if (code <= 0) throw new IOException("没有已下载的更新包");
                verifyDownloadedPackage(app, UpdatePolicy.cachedApk(app.getCacheDir()), code,
                        state.getString(PENDING_SHA, ""), state.getLong(PENDING_BYTES, 0));
            } catch (Exception failure) {
                error = message(failure);
                clearPending(app);
                cancelNotice(app, NOTICE_READY);
            }
            String failure = error;
            MAIN.post(() -> {
                INSTALLING.set(false);
                Activity current = target.get();
                if (!usable(current)) return;
                if (failure != null) {
                    showMessage(current, "安装更新失败", failure);
                    return;
                }
                if (!canInstall(app)) {
                    prefs(app).edit().putBoolean(AWAIT_PERMISSION, true).apply();
                    try {
                        current.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + app.getPackageName())));
                    } catch (Exception denied) {
                        prefs(app).edit().putBoolean(AWAIT_PERMISSION, false).apply();
                        showMessage(current, "安装权限", "安装权限设置打开失败，请在应用设置中允许安装未知应用。");
                    }
                    return;
                }
                Uri uri = Uri.parse("content://" + app.getPackageName() + ".updates/apk");
                Intent install = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                install.setClipData(ClipData.newRawUri("更新 APK", uri));
                try {
                    current.startActivity(install);
                    prefs(app).edit().putBoolean(AWAIT_PERMISSION, false).apply();
                    cancelNotice(app, NOTICE_READY);
                } catch (Exception missing) {
                    showMessage(current, "安装更新失败", "系统安装器打开失败，请稍后重试。");
                }
            });
        });
    }

    private static void clearPending(Context context) {
        prefs(context).edit().remove(PENDING_CODE).remove(PENDING_SHA).remove(PENDING_BYTES).remove(AWAIT_PERMISSION).apply();
    }

    private static void notifyAvailable(Context context, UpdatePolicy.Release release) {
        notify(context, NOTICE_UPDATE, ACTION_SHOW_UPDATE, "大肥鱼提醒 " + release.version + " 可用", "点按查看并下载更新");
    }

    private static void notifyReady(Context context, UpdatePolicy.Release release) {
        notify(context, NOTICE_READY, ACTION_INSTALL_UPDATE, "大肥鱼提醒 " + release.version + " 更新已下载", "点按安装新版本");
    }

    private static void notify(Context context, int id, String action, String title, String text) {
        try {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null || Build.VERSION.SDK_INT >= 33
                    && context.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) return;
            if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(new NotificationChannel(CHANNEL,
                    "应用更新", NotificationManager.IMPORTANCE_DEFAULT));
            Intent intent = new Intent().setClassName(context, "com.dayu.xueyetixing.MainActivity").setAction(action)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pending = PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
            manager.notify(id, builder.setSmallIcon(android.R.drawable.stat_sys_download_done).setContentTitle(title)
                    .setContentText(text).setContentIntent(pending).setAutoCancel(true).build());
        } catch (RuntimeException ignored) {}
    }

    private static void cancelNotice(Context context, int id) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.cancel(id);
    }

    private static String message(Exception failure) {
        if (failure instanceof java.net.UnknownHostException) return "网络连接失败，请检查网络后重试。";
        if (failure instanceof java.net.SocketTimeoutException) return "更新请求超时，请重试。";
        if (failure instanceof javax.net.ssl.SSLException) return "更新服务器安全连接失败。";
        String text = failure.getMessage();
        if (text == null || text.isEmpty() || text.contains("http") || text.contains("?")) return "更新暂时失败，请重试。";
        return text.length() > 180 ? text.substring(0, 180) : text;
    }

    public static final class CheckJob extends JobService {
        private int generation;

        @Override public boolean onStartJob(JobParameters params) {
            int token = ++generation;
            Context app = getApplicationContext();
            check(app, (release, error) -> {
                if (token != generation) return;
                try {
                    if (error == null && UpdatePolicy.shouldOfferUpdate(release, currentVersionCode(app))) notifyAvailable(app, release);
                    else if (error == null) cancelNotice(app, NOTICE_UPDATE);
                } finally {
                    jobFinished(params, false);
                }
            });
            return true;
        }

        @Override public boolean onStopJob(JobParameters params) {
            generation++;
            return true;
        }
    }

    public static final class FileProvider extends ContentProvider {
        @Override public void attachInfo(Context context, ProviderInfo info) {
            if (info.exported || !info.grantUriPermissions) throw new SecurityException("Update provider configuration invalid");
            super.attachInfo(context, info);
        }

        @Override public boolean onCreate() { return true; }

        private File file(Uri uri) throws FileNotFoundException {
            try {
                if (!UpdatePolicy.validContentUri(uri.toString(), getContext().getPackageName())) throw new IOException();
                File apk = UpdatePolicy.cachedApk(getContext().getCacheDir());
                if (!apk.isFile()) throw new IOException();
                return apk;
            } catch (Exception invalid) { throw new FileNotFoundException("Unknown update file"); }
        }

        @Override public String getType(Uri uri) {
            try { file(uri); return "application/vnd.android.package-archive"; }
            catch (FileNotFoundException invalid) { return null; }
        }

        @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            if (!"r".equals(mode) && !"rt".equals(mode)) throw new FileNotFoundException("Read-only update file");
            return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY);
        }

        @Override public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
            File apk;
            try { apk = file(uri); } catch (FileNotFoundException invalid) { return null; }
            String[] columns = projection == null ? new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE} : projection;
            MatrixCursor cursor = new MatrixCursor(columns);
            Object[] values = new Object[columns.length];
            for (int i = 0; i < columns.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) values[i] = APK_NAME;
                else if (OpenableColumns.SIZE.equals(columns[i])) values[i] = apk.length();
            }
            cursor.addRow(values);
            return cursor;
        }

        @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
        @Override public int delete(Uri uri, String where, String[] args) { throw new UnsupportedOperationException(); }
        @Override public int update(Uri uri, ContentValues values, String where, String[] args) { throw new UnsupportedOperationException(); }
    }
}
