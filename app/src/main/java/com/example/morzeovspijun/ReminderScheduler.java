package com.example.morzeovspijun;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

public final class ReminderScheduler {

    private static final String PREFS_NAME = "settings";
    private static final String KEY_REMINDER = "reminder";
    private static final int REMINDER_HOUR = 18;

    private ReminderScheduler() { }

    public static void enable(Context context) {
        // sledećih 18:00; ako je to danas već prošlo, onda sutra
        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        time.set(Calendar.MINUTE, 0);
        time.set(Calendar.SECOND, 0);
        time.set(Calendar.MILLISECOND, 0);
        if (time.getTimeInMillis() <= System.currentTimeMillis()) {
            time.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, time.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, getPendingIntent(context));
        setEnabled(context, true);
    }

    public static void disable(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(getPendingIntent(context));
        setEnabled(context, false);
    }

    public static boolean isEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_REMINDER, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_REMINDER, enabled).apply();
    }

    public static void sendNow(Context context) {
        ReminderReceiver.showNotification(context, "Podsetnik je uključen. Vidimo se svaki dan u 18:00.");
    }

    // isti PendingIntent za zakazivanje i otkazivanje, inače cancel ne bi našao alarm
    private static PendingIntent getPendingIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }
}
