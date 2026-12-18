package com.example.lifeos;

import android.app.*;
import android.content.*;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String title=i.getStringExtra("title");
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(c,"lifeos_reminders") : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("LifeOS reminder")
         .setContentText(title==null?"Time for your planned routine":title).setAutoCancel(true);
        NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("lifeos_reminders","Routine reminders",NotificationManager.IMPORTANCE_DEFAULT));
        if(Build.VERSION.SDK_INT<33 || c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")==android.content.pm.PackageManager.PERMISSION_GRANTED)
            nm.notify((int)System.currentTimeMillis(),b.build());
    }
}
