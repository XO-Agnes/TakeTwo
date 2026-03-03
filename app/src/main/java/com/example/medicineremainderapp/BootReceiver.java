package com.example.medicineremainderapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver
{
    @Override
    public void onReceive(Context context, Intent intent)
    {
        if(Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))
        {
            SharedPreferences p =
                    context.getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

            boolean timingsConfigured =
                    p.contains("slot_morning_hour") &&
                            p.contains("slot_afternoon_hour") &&
                            p.contains("slot_evening_hour") &&
                            p.contains("slot_night_hour");

            int userCount = p.getInt("userCount", 0);

            if(timingsConfigured && userCount > 0)
            {
                AlarmScheduler.scheduleAll(context);
            }
        }
    }
}