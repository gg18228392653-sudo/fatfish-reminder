package com.dayu.xueyetixing;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.time.LocalTime;
import java.util.Locale;
import java.util.function.Consumer;

final class TimeEntry {
    private final SoftUi ui;
    private final EditText hour, minute;
    private final TextView error;

    TimeEntry(SoftUi ui, LocalTime initial, boolean optional, Consumer<LocalTime> save) {
        this.ui = ui;
        Context context = ui.themed();
        LinearLayout body = column(context);
        body.setPadding(ui.dp(24), ui.dp(12), ui.dp(24), ui.dp(8));
        TextView hint = ui.text("24 小时制 · 点数字输入，或用 − / + 调整", 13, ui.muted, false);
        body.addView(hint);
        LinearLayout fields = new LinearLayout(context);
        fields.setGravity(Gravity.CENTER_VERTICAL);
        fields.setPadding(0, ui.dp(16), 0, 0);
        hour = field(fields, "小时", initial.getHour(), 24);
        TextView colon = ui.text(":", 26, ui.muted, true);
        colon.setGravity(Gravity.CENTER);
        colon.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            android.graphics.Rect bounds = new android.graphics.Rect();
            colon.getPaint().getTextBounds(":", 0, 1, bounds);
            colon.setTranslationY(colon.getHeight() / 2f - colon.getBaseline() - bounds.exactCenterY());
        });
        LinearLayout.LayoutParams colonParams = new LinearLayout.LayoutParams(ui.dp(26), ui.dp(62));
        colonParams.gravity = Gravity.TOP;
        colonParams.topMargin = ui.dp(26);
        fields.addView(colon, colonParams);
        minute = field(fields, "分钟", initial.getMinute(), 60);
        body.addView(fields);
        error = ui.text("", 13, ui.dark ? 0xFFFFB4AB : 0xFF9F231B, false);
        error.setPadding(0, ui.dp(8), 0, 0);
        error.setVisibility(TextView.GONE);
        error.setAccessibilityLiveRegion(TextView.ACCESSIBILITY_LIVE_REGION_POLITE);
        body.addView(error);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(body);
        body.setFocusableInTouchMode(true);
        body.requestFocus();
        AlertDialog.Builder builder = new AlertDialog.Builder(context).setTitle("选择时间").setView(scroll)
                .setNegativeButton("取消", null).setPositiveButton("确定", null);
        if (optional) builder.setNeutralButton("不设时间", (d, w) -> save.accept(null));
        AlertDialog dialog = builder.create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        ui.finishDialog(dialog);
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            int h = number(hour), m = number(minute);
            if (h < 0 || h > 23 || m < 0 || m > 59) {
                error.setText("请输入有效时间（小时 00–23，分钟 00–59）");
                error.setVisibility(TextView.VISIBLE);
                (h < 0 || h > 23 ? hour : minute).requestFocus();
                return;
            }
            dialog.dismiss();
            save.accept(LocalTime.of(h, m));
        });
    }

    private EditText field(LinearLayout fields, String label, int value, int limit) {
        LinearLayout group = column(fields.getContext());
        fields.addView(group, new LinearLayout.LayoutParams(0, -2, 1));
        EditText input = new EditText(fields.getContext());
        input.setId(android.view.View.generateViewId());
        TextView title = ui.text(label, 13, ui.muted, true);
        title.setGravity(Gravity.CENTER);
        title.setLabelFor(input.getId());
        group.addView(title, new LinearLayout.LayoutParams(-1, ui.dp(26)));
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setIncludeFontPadding(false);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});
        input.setSelectAllOnFocus(true);
        input.setGravity(Gravity.CENTER);
        input.setTextSize(30);
        input.setTextColor(ui.ink);
        input.setPadding(0, 0, 0, 0);
        input.setBackground(ui.shape(ui.tonal, 18));
        input.setText(twoDigits(value));
        RoundedFonts.apply(input, true);
        group.addView(input, new LinearLayout.LayoutParams(-1, ui.dp(62)));
        LinearLayout steps = new LinearLayout(fields.getContext());
        for (int delta : new int[]{-1, 1}) {
            boolean increase = delta > 0;
            TextView button = ui.button(increase ? "+" : "−", () -> {
                int current = number(input);
                input.setText(twoDigits(Math.floorMod((current < 0 ? 0 : current) + delta, limit)));
            }, false);
            button.setContentDescription((increase ? "增加" : "减少") + "一" + label);
            button.setTextSize(21);
            button.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ui.dp(48), 1);
            if (increase) params.leftMargin = ui.dp(6);
            steps.addView(button, params);
        }
        LinearLayout.LayoutParams stepsParams = new LinearLayout.LayoutParams(-1, -2);
        stepsParams.topMargin = ui.dp(8);
        group.addView(steps, stepsParams);
        return input;
    }

    private static LinearLayout column(Context context) {
        LinearLayout result = new LinearLayout(context);
        result.setOrientation(LinearLayout.VERTICAL);
        return result;
    }

    private static int number(EditText input) {
        try { return Integer.parseInt(input.getText().toString()); }
        catch (NumberFormatException invalid) { return -1; }
    }

    private static String twoDigits(int value) { return String.format(Locale.ROOT, "%02d", value); }
}
