package com.dayu.xueyetixing;

import android.content.Context;
import android.content.SharedPreferences;

public final class ThemeDefaults {
    private static final String MIGRATION="theme_system_default_v1";
    private ThemeDefaults(){}
    public static void install(Context context){
        CourseDedupMigration.install(context);
        SchoolTimetable.install(context);
        AppUpdater.scheduleDailyCheck(context);
        SharedPreferences prefs=context.getSharedPreferences("setup",0);
        if(!prefs.getBoolean(MIGRATION,false))prefs.edit().putString("theme","SYSTEM").putBoolean(MIGRATION,true).apply();
    }
    public static String mode(Context context){
        String value=context.getSharedPreferences("setup",0).getString("theme","SYSTEM");
        return "DARK".equals(value)||"LIGHT".equals(value)?value:"SYSTEM";
    }
    public static boolean isDark(Context context,String mode){
        return "DARK".equals(mode)||(!"LIGHT".equals(mode)&&(context.getResources().getConfiguration().uiMode&48)==32);
    }
}
