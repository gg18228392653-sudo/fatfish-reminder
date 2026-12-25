package com.dayu.xueyetixing;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ExamCountdown {
    private static final String EXPIRE = "com.dayu.xueyetixing.EXAM_EXPIRE";
    private static long armedAt = -1;
    private static boolean checking;

    private ExamCountdown() {}

    public static List<Exam> upcoming(StudyState state) {
        LocalDate today = LocalDate.now();
        List<Exam> result = new ArrayList<>();
        for (Exam exam : state.getExams()) if (!exam.getDate().isBefore(today)) result.add(exam);
        result.sort(Comparator.comparing(Exam::getDate));
        return result;
    }

    static void observe(Context context, StudyState state) {
        if (state == null) return;
        List<Exam> exams = upcoming(state);
        schedule(context, exams, false);
        if (exams.size() != state.getExams().size() && !checking) {
            checking = true;
            prune(context, () -> checking = false);
        }
    }

    private static void schedule(Context context, List<Exam> exams, boolean reset) {
        long at = exams.isEmpty() ? 0 : exams.get(0).getDate().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        if (!reset && at == armedAt) return;
        AlarmManager alarm = context.getSystemService(AlarmManager.class);
        if (alarm == null) return;
        Intent intent = new Intent().setClassName(context, "com.dayu.xueyetixing.ReminderReceiver").setAction(EXPIRE);
        PendingIntent operation = PendingIntent.getBroadcast(context, 52, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        if (at == 0) alarm.cancel(operation);
        else {
            try {
                if (Build.VERSION.SDK_INT < 31 || alarm.canScheduleExactAlarms()) alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation);
                else alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation);
            } catch (SecurityException changedPermission) {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation);
            }
        }
        armedAt = at;
    }

    private static void prune(Context context, Runnable finished) {
        StoreBridge.save(context, state -> {
            List<Exam> exams = upcoming(state);
            if (exams.size() == state.getExams().size()) return state;
            return new StudyState(state.getTodos(), state.getCourses(), exams, state.getConfig(), state.getReady(),
                    state.getSent(), state.getArmedKeys(), state.getAlarmTimes());
        }, error -> {
            if (error != null) { finished.run(); return; }
            StoreBridge.load(context, (state, failure) -> {
                try { if (state != null) schedule(context, upcoming(state), true); }
                finally { finished.run(); }
            });
        });
    }

    public static boolean onReceive(BroadcastReceiver receiver, Context context, Intent intent) {
        String action = intent.getAction();
        if (EXPIRE.equals(action)) {
            BroadcastReceiver.PendingResult pending = receiver.goAsync();
            prune(context.getApplicationContext(), pending::finish);
            return true;
        }
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED.equals(action)) {
            Context app = context.getApplicationContext();
            armedAt = -1;
            BroadcastReceiver.PendingResult pending = receiver.goAsync();
            prune(app, () -> ReminderEngine.INSTANCE.onReceive(app, intent, pending));
            return true;
        }
        return false;
    }
}
