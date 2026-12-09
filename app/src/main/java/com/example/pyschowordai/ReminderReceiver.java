package com.example.pyschowordai;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public final class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL = "daily_review";
    static void schedule(Context context, boolean enabled) {
        AlarmManager manager = context.getSystemService(AlarmManager.class);
        PendingIntent event = PendingIntent.getBroadcast(context, 31, new Intent(context, ReminderReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        if (!enabled) { manager.cancel(event); return; }
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, 19);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_MONTH, 1);
        manager.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), AlarmManager.INTERVAL_DAY, event);
    }
    @Override public void onReceive(Context context, Intent received) {
        FirebaseRepository repository = new FirebaseRepository(context);
        Users user = repository.currentUser();
        if (user == null || !repository.remindersEnabled(user.getUid())) return;
        if (Intent.ACTION_BOOT_COMPLETED.equals(received.getAction())) { schedule(context, true); return; }
        int count = repository.getDueWords(user.getUid()).size();
        if (count == 0) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (!manager.areNotificationsEnabled()) return;
        Notification.Builder builder = new Notification.Builder(context);
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, "תזכורות תרגול", NotificationManager.IMPORTANCE_DEFAULT));
            builder.setChannelId(CHANNEL);
        }
        PendingIntent open = PendingIntent.getActivity(context, 32, new Intent(context, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        manager.notify(1, builder.setContentTitle("PsychoWord AI").setContentText(count + " מילים מוכנות לתרגול")
                .setSmallIcon(android.R.drawable.ic_popup_reminder).setContentIntent(open).setAutoCancel(true).build());
    }
}
