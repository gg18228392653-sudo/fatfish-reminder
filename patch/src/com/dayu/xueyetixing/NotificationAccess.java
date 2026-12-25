package com.dayu.xueyetixing;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.provider.Settings;
import android.os.Build;

public final class NotificationAccess {
    public static final String CHANNEL="EVENT";
    public static void prepare(Context c){NotificationManager nm=c.getSystemService(NotificationManager.class);NotificationChannel old=nm.getNotificationChannel(CHANNEL);NotificationChannel channel=new NotificationChannel(CHANNEL,"提醒通知",old==null?NotificationManager.IMPORTANCE_HIGH:old.getImportance());if(old==null){channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build());channel.enableVibration(true);channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);}else{channel.setSound(old.getSound(),old.getAudioAttributes());channel.enableVibration(old.shouldVibrate());}nm.createNotificationChannel(channel);}
    public static boolean enabled(Context c){NotificationManager nm=c.getSystemService(NotificationManager.class);NotificationChannel channel=nm.getNotificationChannel(CHANNEL);return nm.areNotificationsEnabled()&&channel!=null&&channel.getImportance()>0;}
    public static Intent settings(Context c){NotificationManager nm=c.getSystemService(NotificationManager.class);Intent intent=new Intent(nm.areNotificationsEnabled()?Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS:Settings.ACTION_APP_NOTIFICATION_SETTINGS);intent.putExtra(Settings.EXTRA_APP_PACKAGE,c.getPackageName());if(nm.areNotificationsEnabled())intent.putExtra(Settings.EXTRA_CHANNEL_ID,CHANNEL);return intent;}
}
