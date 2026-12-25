package com.dayu.xueyetixing;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/** Permission controls shared by onboarding and reminder settings. */
final class ReminderSetup extends LinearLayout {
    private ViewTreeObserver observer;
    private final ViewTreeObserver.OnWindowFocusChangeListener focus = focused -> {
        if (focused) {
            render();
            ReminderEngine.INSTANCE.refresh(getContext().getApplicationContext());
        }
    };

    ReminderSetup(Context context) {
        super(context);
        setOrientation(VERTICAL);
        render();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        observer = getViewTreeObserver();
        observer.addOnWindowFocusChangeListener(focus);
        render();
    }

    @Override protected void onDetachedFromWindow() {
        if (observer != null && observer.isAlive()) observer.removeOnWindowFocusChangeListener(focus);
        observer = null;
        super.onDetachedFromWindow();
    }

    private void render() {
        Context context = getContext();
        SoftUi ui = new SoftUi(context);
        removeAllViews();
        setPadding(ui.dp(16), ui.dp(15), ui.dp(16), ui.dp(14));
        ui.surface(this, 24);
        TextView title = ui.text("提醒授权", 17, ui.ink, true);
        addView(title);
        NotificationManager notifications = context.getSystemService(NotificationManager.class);
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        PowerManager battery = context.getSystemService(PowerManager.class);
        boolean canNotify = notifications != null && notifications.areNotificationsEnabled();
        boolean exact = Build.VERSION.SDK_INT < 31 || alarms != null && alarms.canScheduleExactAlarms();
        boolean unrestrained = battery != null && battery.isIgnoringBatteryOptimizations(context.getPackageName());
        action(ui, "bell", "通知权限", "在通知栏显示提醒", canNotify, "已开启", "去开启", () -> notifications(context));
        action(ui, "clock", "准时提醒", "按设定的时间发送", exact, "已允许", "去授权", () -> {
            if (Build.VERSION.SDK_INT >= 31) launch(context, new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, appUri(context)));
            else details(context);
        });
        action(ui, "battery", "后台运行", "管理省电策略与自启动", unrestrained, "已豁免省电", "去设置", this::backgroundHelp);
    }

    private void action(SoftUi ui, String icon, String title, String detail, boolean granted,
                        String active, String inactive, Runnable run) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(ui.dp(10), ui.dp(9), ui.dp(10), ui.dp(9));
        row.setMinimumHeight(ui.dp(58));
        ui.ripple(row, ui.bg, 16);
        int accent = "bell".equals(icon) ? ui.primary : "clock".equals(icon)
                ? (ui.dark ? 0xFFD6BEFF : 0xFF664592) : (ui.dark ? 0xFFF0CA96 : 0xFF845426);
        row.addView(new SettingsPanel.Glyph(getContext(), icon, accent), new LayoutParams(ui.dp(22), ui.dp(22)));
        LinearLayout labels = new LinearLayout(getContext());
        labels.setOrientation(VERTICAL);
        LayoutParams labelParams = new LayoutParams(0, -2, 1);
        labelParams.leftMargin = ui.dp(9);
        labelParams.rightMargin = ui.dp(6);
        row.addView(labels, labelParams);
        labels.addView(ui.text(title, 15, ui.ink, true));
        TextView description = ui.text(detail, 12, ui.muted, false);
        description.setPadding(0, ui.dp(4), 0, 0);
        labels.addView(description);
        int fill = granted ? (ui.dark ? 0xFF1D4034 : 0xFFDDF0E5) : (ui.dark ? 0xFF482F21 : 0xFFF6E7D4);
        int ink = granted ? (ui.dark ? 0xFF9FE0BA : 0xFF245D41) : (ui.dark ? 0xFFF5C492 : 0xFF814A20);
        String state = granted ? active : inactive;
        TextView status = ui.text(state, 12, ink, true);
        status.setGravity(Gravity.CENTER);
        status.setPadding(ui.dp(10), ui.dp(7), ui.dp(10), ui.dp(7));
        status.setBackground(ui.shape(fill, 99));
        row.addView(status);
        row.setContentDescription(title + "，" + state + "，" + detail);
        row.setOnClickListener(v -> { SoftUi.feedback(v); run.run(); });
        LayoutParams params = new LayoutParams(-1, -2);
        params.topMargin = ui.dp(8);
        addView(row, params);
    }

    private void backgroundHelp() {
        Context context = getContext();
        SoftUi ui = new SoftUi(context);
        AlertDialog.Builder dialog = new AlertDialog.Builder(ui.themed()).setTitle("后台运行设置")
                .setMessage("在系统设置中将大肥鱼提醒的省电策略设为「无限制」。如果系统提供后台自启动选项，也可将它开启。")
                .setPositiveButton("电池优化", (d, button) -> launch(context, new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)))
                .setNegativeButton("应用信息", (d, button) -> details(context));
        if (isXiaomi()) dialog.setNeutralButton("后台自启动", (d, button) -> launch(context, new Intent().setClassName(
                "com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")));
        ui.finishDialog(dialog.create());
    }

    private static boolean isXiaomi() {
        String maker = (Build.MANUFACTURER + " " + Build.BRAND).toLowerCase(Locale.ROOT);
        return maker.contains("xiaomi") || maker.contains("redmi") || maker.contains("poco");
    }

    private static void notifications(Context context) {
        Activity activity = PageSwipe.owner(context);
        if (activity != null && Build.VERSION.SDK_INT >= 33
                && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            if (!activity.getPreferences(Context.MODE_PRIVATE).getBoolean("notification_prompted", false)
                    || activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                activity.getPreferences(Context.MODE_PRIVATE).edit().putBoolean("notification_prompted", true).apply();
                activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2601);
                return;
            }
        }
        launch(context, new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.getPackageName()));
    }

    private static Uri appUri(Context context) { return Uri.fromParts("package", context.getPackageName(), null); }

    private static void details(Context context) {
        try { start(context, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, appUri(context))); }
        catch (android.content.ActivityNotFoundException | SecurityException ignored) { }
    }

    private static void launch(Context context, Intent intent) {
        try { start(context, intent); }
        catch (android.content.ActivityNotFoundException | SecurityException ignored) { details(context); }
    }

    private static void start(Context context, Intent intent) {
        Activity activity = PageSwipe.owner(context);
        if (activity != null) activity.startActivity(intent);
        else context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
}
