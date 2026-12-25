package com.dayu.xueyetixing;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.webkit.WebMessage;
import android.webkit.WebMessagePort;
import android.webkit.WebView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;
import org.json.JSONObject;

/** Receives the original workbook from the authenticated timetable document. */
final class HainanExport {
    static final String ORIGIN = "https://jxgl.hainanu.edu.cn";
    static final String HINT = "打开学期课表，点上方「导出」导入全学期";
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private final CourseImportActivity activity;
    private final WebView view;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable timeout = () -> fail("海大课表下载超时，请重新点击「导出」");
    private WebMessagePort channel;
    private ByteArrayOutputStream workbook;
    private String semester;
    private LocalDate startDate;
    private boolean parsing, connecting;
    private int attempt;

    HainanExport(CourseImportActivity activity, WebView view) {
        this.activity = activity;
        this.view = view;
    }

    static boolean supports(String address) {
        try {
            URI uri = URI.create(address);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || !CourseImportActivity.HAINAN_HOST.equalsIgnoreCase(uri.getHost())
                    || uri.getRawUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != 443)) return false;
            String path = uri.getRawPath();
            return "/jsxsd/xskb/xskb_list.do".equals(path) || "/jsxsd/framework/xsMainV.htmlx".equals(path);
        } catch (RuntimeException invalid) { return false; }
    }

    boolean busy() { return workbook != null || parsing; }

    void connect() {
        if (!current() || channel != null || connecting) return;
        final String script;
        try (InputStream input = activity.getAssets().open("hainanu-export.js");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            for (int n; (n = input.read(buffer)) != -1;) output.write(buffer, 0, n);
            script = output.toString("UTF-8");
        } catch (IOException failure) {
            fail("海大导出适配器加载失败，请返回后重试");
            return;
        }
        connecting = true;
        String nonce = UUID.randomUUID().toString();
        view.evaluateJavascript(script.replace("__NATIVE_NONCE__", JSONObject.quote(nonce)), result -> {
            connecting = false;
            if (!current() || channel != null) return;
            WebMessagePort[] ports = view.createWebMessageChannel();
            channel = ports[0];
            channel.setWebMessageCallback(new WebMessagePort.WebMessageCallback() {
                @Override public void onMessage(WebMessagePort port, WebMessage message) {
                    if (port == channel && current()) receive(message.getData());
                }
            });
            // WebView delivers this port to the top-level document only at this exact HTTPS origin.
            view.postWebMessage(new WebMessage(nonce, new WebMessagePort[]{ports[1]}), Uri.parse(ORIGIN));
        });
    }

    private boolean current() {
        return activity.hainanExport == this && activity.web == view && "web".equals(activity.stage)
                && !activity.webFailed && !activity.isFinishing() && !activity.isDestroyed() && supports(view.getUrl());
    }

    private void receive(String data) {
        try {
            if (data == null || data.length() > 12000) throw new IOException();
            JSONObject message = new JSONObject(data);
            switch (message.getString("type")) {
                case "ready": activity.webStatus(HINT, false); break;
                case "start": start(message.getString("semester")); break;
                case "chunk": append(message.getString("data")); break;
                case "end": if (workbook != null) parse(); break;
                case "error":
                    String code = message.optString("code");
                    if ("size".equals(code)) fail("海大课表文件超过 2 MB，请检查导出结果");
                    else if ("form".equals(code) || "changed".equals(code)) fail("请刷新海大学期课表，再点上方「导出」");
                    else fail("海大课表下载失败，请检查登录状态和网络后重试");
                    break;
                default: break;
            }
        } catch (Exception invalid) { fail("海大课表文件接收失败，请重新导出"); }
    }

    private void start(String term) {
        if (busy()) return;
        if (activity.previewBusy || activity.saving || activity.committed || activity.importState == null) {
            reset();
            return;
        }
        LocalDate date = destinationDate(activity, activity.importState, term);
        if (!matchesTerm(term, date)) {
            fail("网页学期与 App 的学期开始日期不一致。请切换网页学期，或在 App 设置中校对学期开始日期。");
            return;
        }
        semester = term;
        startDate = date;
        workbook = new ByteArrayOutputStream();
        main.postDelayed(timeout, 30000);
        activity.webStatus("正在下载海大全学期课表…", false);
    }

    static LocalDate destinationDate(android.content.Context activity, StudyState state, String term) {
        LocalDate explicit = SemesterSelection.explicit(activity);
        if (explicit != null) return explicit;
        for (Course course : state.getCourses()) if (!course.getSample()) return state.getConfig().getSemester();
        // The reference schedule’s week 14 began 2026-11-30. This default only applies to an empty schedule.
        if ("2026-2027-1".equals(term)) return LocalDate.of(2026, 8, 31);
        return state.getConfig().getSemester();
    }

    static boolean matchesTerm(String term, LocalDate date) {
        if (date == null || !term.matches("20\\d{2}-20\\d{2}-[12]")) return false;
        int first = Integer.parseInt(term.substring(0, 4));
        if (Integer.parseInt(term.substring(5, 9)) != first + 1) return false;
        boolean autumn = term.endsWith("-1");
        return date.getYear() == first + (autumn ? 0 : 1)
                && (autumn ? date.getMonthValue() >= 8 : date.getMonthValue() <= 7);
    }

    private void append(String encoded) throws IOException {
        if (workbook == null) return;
        byte[] bytes = Base64.decode(encoded, Base64.NO_WRAP);
        if (bytes.length == 0 || bytes.length > 8192 || workbook.size() + bytes.length > MAX_BYTES) throw new IOException();
        workbook.write(bytes, 0, bytes.length);
    }

    private void parse() {
        main.removeCallbacks(timeout);
        byte[] bytes = workbook.toByteArray();
        workbook = null;
        parsing = true;
        int request = ++attempt;
        String term = semester;
        LocalDate date = startDate;
        Config config = activity.importState.getConfig();
        activity.webStatus("正在识别海大课表…", false);
        new Thread(() -> {
            try {
                String source = CourseImportFile.readHainanExport(bytes, term);
                CourseImportParser.Result result = CourseImportParser.parse(source, config);
                if (result.courses.isEmpty()) throw new IOException();
                main.post(() -> {
                    if (!current() || attempt != request) return;
                    activity.saveHainanExport(result, date, term);
                });
            } catch (Exception unreadable) {
                main.post(() -> {
                    if (current() && attempt == request) fail("未能核对 Excel 课表的学期或节次，请刷新页面再导出，或用文件导入核对");
                });
            }
        }, "hainanu-export").start();
    }

    void fail(String text) {
        reset();
        if (current()) activity.webStatus(text, false);
    }

    private void reset() {
        main.removeCallbacks(timeout);
        attempt++;
        workbook = null;
        parsing = false;
        send("reset");
    }

    private void send(String value) {
        if (channel != null) try { channel.postMessage(new WebMessage(value)); }
        catch (IllegalStateException ignored) { /* The WebView has moved to another document. */ }
    }

    void close() {
        reset();
        if (channel != null) {
            send("close");
            channel.close();
            channel = null;
        }
    }
}
