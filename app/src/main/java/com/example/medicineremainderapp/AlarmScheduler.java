package com.example.medicineremainderapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

public class AlarmScheduler
{
    public static void scheduleAll(Context context)
    {
        SharedPreferences p =
                context.getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        schedule(context, "morning",
                p.getInt("slot_morning_hour", 8),
                p.getInt("slot_morning_minute", 0),
                100);

        schedule(context, "afternoon",
                p.getInt("slot_afternoon_hour", 13),
                p.getInt("slot_afternoon_minute", 0),
                200);

        schedule(context, "evening",
                p.getInt("slot_evening_hour", 18),
                p.getInt("slot_evening_minute", 0),
                300);

        schedule(context, "night",
                p.getInt("slot_night_hour", 21),
                p.getInt("slot_night_minute", 0),
                400);
    }

    private static void schedule(Context context, String slot, int hour, int minute, int req)
    {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);

        if(cal.before(Calendar.getInstance()))
            cal.add(Calendar.DAY_OF_MONTH, 1);

        Intent i = new Intent(context, ReminderReceiver.class);
        i.putExtra("slot", slot);

        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                req,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                pi
        );
    }
}