package com.dayu.xueyetixing;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public final class ReminderOptions extends LinearLayout {
    private static final String[] LABELS = {"早间提醒", "午间提醒", "晚间复盘"};
    private final boolean onboarding;
    private final LinearLayout cards;
    private SoftUi ui;
    private Config config;
    private Function1<Function1<Config, Config>, Unit> change;

    ReminderOptions(Context context, boolean onboarding) {
        super(context);
        this.onboarding = onboarding;
        setOrientation(VERTICAL);
        cards = new LinearLayout(context);
        cards.setOrientation(VERTICAL);
        if (onboarding) addView(new ReminderSetup(context));
        addView(cards, new LinearLayout.LayoutParams(-1, -2));
    }

    public static void render(Config config, Function1<Function1<Config, Config>, Unit> change, Composer composer, int flags) {
        Modifier width = SizeKt.fillMaxWidth$default(Modifier.Companion, 1f, 0, null);
        AndroidView_androidKt.AndroidView((Function1<Context, View>) c -> new ReminderOptions(c, true), width,
                (Function1<View, Unit>) view -> { ((ReminderOptions)view).bind(config, change); return Unit.INSTANCE; }, composer, 0, 0);
    }

    void bind(Config next, Function1<Function1<Config, Config>, Unit> save) {
        change = save;
        if (next.equals(config)) return;
        config = next;
        drawCards();
    }

    private void drawCards() {
        ui = new SoftUi(getContext());
        cards.removeAllViews();
        for (int index = 0; index < LABELS.length; index++) {
            int selected = index;
            Timing timing = timing(config, index);
            LinearLayout card = column();
            card.setPadding(ui.dp(16), ui.dp(10), ui.dp(16), ui.dp(14));
            ui.surface(card, 24);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.topMargin = ui.dp(index == 0 && !onboarding ? 0 : 14);
            cards.addView(card, params);
            int accent = accent(index);
            addSwitch(card, LABELS[index], timing.getEnabled(), index, enabled -> updateTiming(selected, old -> {
                Set<DayOfWeek> days = old.getDays();
                if (enabled && days.isEmpty()) days = EnumSet.allOf(DayOfWeek.class);
                return new Timing(old.getTime(), days, enabled);
            }));
            if (!timing.getEnabled()) continue;
            if (index == 1) {
                timeRow(card, "有课时", config.getClassNoon(), accent, time -> save(old ->
                        new Config(old.getSemester(), old.getPeriods(), old.getMorning(), old.getNoon(),
                                time, old.getEvening(), old.getAfterClass(), old.getClosing())));
            }
            if (index == 2) {
                addSwitch(card, "末节课后 45 分钟", config.getAfterClass(), index, after -> save(old ->
                        new Config(old.getSemester(), old.getPeriods(), old.getMorning(), old.getNoon(),
                                old.getClassNoon(), old.getEvening(), after, old.getClosing())));
            }
            String label = index == 1 || index == 2 && config.getAfterClass() ? "无课时" : "发送时间";
            timeRow(card, label, timing.getTime(), accent, time -> updateTiming(selected, old ->
                    new Timing(time, old.getDays(), old.getEnabled())));
            dayButtons(card, selected, timing.getDays());
            if (index == 2) closingRow(card);
        }
    }

    private int accent(int index) {
        if (index == 0) return ui.dark ? 0xFFF2CC8E : 0xFF815319;
        if (index == 1) return ui.dark ? 0xFF91DCC8 : 0xFF226454;
        return ui.dark ? 0xFFD7C0FF : 0xFF664B90;
    }

    private int tint(int index) {
        if (index == 0) return ui.dark ? 0xFF43321E : 0xFFF5E8CB;
        if (index == 1) return ui.dark ? 0xFF1B3B35 : 0xFFDCF1E9;
        return ui.dark ? 0xFF36284C : 0xFFEEE5F8;
    }

    private int checkedTrack(int index) {
        if (index == 0) return ui.dark ? 0xFFAD7739 : 0xFFCD9558;
        if (index == 1) return ui.dark ? 0xFF3F8C7A : 0xFF6FAE9B;
        return ui.dark ? 0xFF8D6AB0 : 0xFFAB90C8;
    }

    private static Timing timing(Config config, int index) {
        return index == 0 ? config.getMorning() : index == 1 ? config.getNoon() : config.getEvening();
    }

    private LinearLayout column() {
        LinearLayout result = new LinearLayout(getContext());
        result.setOrientation(VERTICAL);
        return result;
    }

    private void addSwitch(LinearLayout card, String title, boolean enabled, int index, java.util.function.Consumer<Boolean> update) {
        Switch toggle = new Switch(ui.themed());
        toggle.setText(title);
        toggle.setTextSize(16);
        toggle.setTextColor(enabled ? accent(index) : ui.ink);
        RoundedFonts.apply(toggle, true);
        toggle.setMinHeight(ui.dp(46));
        toggle.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[0]},
                new int[]{accent(index), ui.muted}));
        toggle.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[0]},
                new int[]{checkedTrack(index), ui.dark ? 0xFF40424D : 0xFFCBC8C3}));
        toggle.setChecked(enabled);
        card.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
        toggle.setOnCheckedChangeListener((view, checked) -> update.accept(checked));
    }

    private void timeRow(LinearLayout card, String label, LocalTime time, int accent, java.util.function.Consumer<LocalTime> update) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(ui.dp(14), 0, ui.dp(14), 0);
        row.setMinimumHeight(ui.dp(48));
        ui.ripple(row, ui.bg, 14);
        row.addView(ui.text(label, 14, ui.ink, false), new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(ui.text(String.format(java.util.Locale.ROOT, "%02d:%02d", time.getHour(), time.getMinute()), 17, accent, true));
        row.setOnClickListener(v -> { SoftUi.feedback(v); ui.time(time, false, update); });
        addDetail(card, row);
    }

    private void dayButtons(LinearLayout card, int index, Set<DayOfWeek> selected) {
        LinearLayout days = new LinearLayout(getContext());
        String names = "一二三四五六日";
        for (int i = 0; i < 7; i++) {
            DayOfWeek day = DayOfWeek.of(i + 1);
            boolean checked = selected.contains(day);
            TextView chip = ui.text(String.valueOf(names.charAt(i)), 13, checked ? accent(index) : ui.muted, checked);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(ui.dp(42));
            chip.setBackground(ui.shape(checked ? tint(index) : ui.bg, 12));
            chip.setContentDescription("周" + names.charAt(i) + (checked ? " 已选" : " 未选"));
            chip.setFocusable(true);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) params.leftMargin = ui.dp(4);
            days.addView(chip, params);
            chip.setOnClickListener(view -> {
                if (checked && timing(config, index).getDays().size() == 1) {
                    android.widget.Toast.makeText(getContext(), "至少选择一天，或关闭这项提醒", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                updateTiming(index, old -> {
                    Set<DayOfWeek> updated = EnumSet.noneOf(DayOfWeek.class);
                    updated.addAll(old.getDays());
                    if (checked) updated.remove(day);
                    else updated.add(day);
                    return updated.isEmpty() ? old : new Timing(old.getTime(), updated, old.getEnabled());
                });
            });
        }
        addDetail(card, days);
    }

    private void closingRow(LinearLayout card) {
        TextView edit = ui.button("晚间收尾文字", () -> {
            android.widget.EditText field = new android.widget.EditText(ui.themed());
            field.setText(config.getClosing());
            field.setHint("可留空");
            new android.app.AlertDialog.Builder(ui.themed()).setTitle("晚间收尾文字")
                    .setView(field).setNegativeButton("取消", null).setPositiveButton("保存", (dialog, button) -> {
                        String closing = field.getText().toString().trim();
                        save(old -> new Config(old.getSemester(), old.getPeriods(), old.getMorning(), old.getNoon(),
                                old.getClassNoon(), old.getEvening(), old.getAfterClass(), closing));
                    }).show();
        }, false);
        addDetail(card, edit);
    }

    private void addDetail(LinearLayout card, View child) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = ui.dp(8);
        card.addView(child, params);
    }

    private void updateTiming(int index, Function1<Timing, Timing> edit) {
        save(old -> {
            Timing timing = edit.invoke(timing(old, index));
            return new Config(old.getSemester(), old.getPeriods(), index == 0 ? timing : old.getMorning(),
                    index == 1 ? timing : old.getNoon(), old.getClassNoon(),
                    index == 2 ? timing : old.getEvening(), old.getAfterClass(), old.getClosing());
        });
    }

    private void save(Function1<Config, Config> edit) {
        Config next = edit.invoke(config);
        if (next.equals(config)) return;
        // The wizard's Kotlin callback applies this edit to the current saved Config.
        change.invoke(edit);
        config = next;
        drawCards();
    }
}
