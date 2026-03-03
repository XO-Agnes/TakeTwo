package com.example.medicineremainderapp;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver
{

    @Override
    public void onReceive(Context c, Intent intent)
    {

        String slot = intent.getStringExtra("slot");

        System.out.println("Receiver triggered for slot: " + slot);

        SharedPreferences p = c.getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        int userCount = p.getInt("userCount", 0);

        StringBuilder message = new StringBuilder();

        for(int i = 0; i < userCount; i++)
        {
            boolean uses = p.getBoolean("user_" + i + "_" + slot, false);

            if(uses)
            {
                String name = p.getString("user_" + i + "_name", "");
                String med = p.getString("user_" + i + "_" + slot + "_med", "");

                message.append(name)
                        .append(" - ")
                        .append(med)
                        .append("\n");
            }
        }

        if(message.length() > 0)
        {
            showNotification(c, slot, message.toString());
        }

        reschedule(c, slot);
    }

    private void showNotification(Context c, String slot, String msg)
    {
        String channelId = "medicine_channel";

        NotificationManager nm =
                (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            NotificationChannel ch =
                    new NotificationChannel(
                            channelId,
                            "Medicine Reminder",
                            NotificationManager.IMPORTANCE_HIGH);

            nm.createNotificationChannel(ch);
        }

        NotificationCompat.Builder b =
                new NotificationCompat.Builder(c, channelId)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(slot.toUpperCase() + " Medicine Reminder")
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                        .setContentText(msg)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        nm.notify(slot.hashCode(), b.build());
    }

    private void reschedule(Context c, String slot)
    {
        SharedPreferences p =
                c.getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        int h = p.getInt("slot_" + slot + "_hour", 8);
        int m = p.getInt("slot_" + slot + "_minute", 0);

        int req = 0;

        if(slot.equals("morning")) req = 100;
        if(slot.equals("afternoon")) req = 200;
        if(slot.equals("evening")) req = 300;
        if(slot.equals("night")) req = 400;

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, h);
        cal.set(Calendar.MINUTE, m);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.DAY_OF_MONTH, 1);

        Intent i = new Intent(c, ReminderReceiver.class);
        i.putExtra("slot", slot);

        PendingIntent pi = PendingIntent.getBroadcast(
                c,
                req,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am =
                (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);

        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                pi
        );
    }
}