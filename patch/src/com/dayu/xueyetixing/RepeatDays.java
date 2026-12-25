package com.dayu.xueyetixing;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.viewinterop.AndroidView_androidKt;
import java.time.DayOfWeek;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

/** Shows every choice for the single day of a weekly repeating todo. */
public final class RepeatDays extends LinearLayout {
    private final SoftUi ui;
    private final TextView[] chips = new TextView[7];
    private Function1<DayOfWeek, Unit> change;

    public static void render(DayOfWeek current, Function1<DayOfWeek, Unit> change, Composer composer, int flags) {
        Modifier width = SizeKt.fillMaxWidth$default(Modifier.Companion, 1f, 0, null);
        AndroidView_androidKt.AndroidView((Function1<Context, View>) RepeatDays::new, width,
                (Function1<View, Unit>) view -> { ((RepeatDays) view).bind(current, change); return Unit.INSTANCE; }, composer, 0, 0);
    }

    private RepeatDays(Context context) {
        super(context);
        ui = new SoftUi(context);
        setOrientation(VERTICAL);
        setPadding(0, ui.dp(4), 0, ui.dp(10));
        TextView label = ui.text("重复星期", 13, ui.muted, true);
        label.setPadding(ui.dp(4), 0, 0, ui.dp(8));
        addView(label);
        LinearLayout row = null;
        for (int i = 0; i < chips.length; i++) {
            if (i == 0 || i == 4) {
                row = new LinearLayout(context);
                row.setWeightSum(4);
                LayoutParams params = new LayoutParams(-1, -2);
                params.bottomMargin = i == 0 ? ui.dp(6) : 0;
                addView(row, params);
            }
            DayOfWeek day = DayOfWeek.of(i + 1);
            TextView chip = ui.text("周" + "一二三四五六日".charAt(i), 14, ui.ink, true);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(ui.dp(44));
            LayoutParams params = new LayoutParams(0, -2, 1);
            if (i % 4 != 0) params.leftMargin = ui.dp(6);
            row.addView(chip, params);
            chip.setOnClickListener(view -> {
                SoftUi.feedback(view);
                if (change != null) { bind(day, change); change.invoke(day); }
            });
            chips[i] = chip;
        }
    }

    private void bind(DayOfWeek day, Function1<DayOfWeek, Unit> callback) {
        change = callback;
        for (int i = 0; i < chips.length; i++) {
            TextView chip = chips[i];
            boolean selected = day != null && day.getValue() == i + 1;
            chip.setSelected(selected);
            chip.setTextColor(selected ? (ui.dark ? 0xFF142440 : android.graphics.Color.WHITE) : ui.ink);
            ui.ripple(chip, selected ? ui.primary : ui.bg, 14);
        }
    }
}
