package com.example.medicineremainderapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;
import java.util.Calendar;

public class ConfirmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        int doseIndex = intent.getIntExtra("doseIndex", 0);

        SharedPreferences prefs =
                context.getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

// Get medicine name
        String medicineName =
                prefs.getString("doseName_" + doseIndex, "Medicine");

// Get current date & time
        Calendar now = Calendar.getInstance();

        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH) + 1;
        int day = now.get(Calendar.DAY_OF_MONTH);
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);

        String dateKey = year + "_" + month + "_" + day;

        String timeString = String.format("%02d:%02d", hour, minute);

// Log format
        String logEntry = medicineName + " | " + timeString + " | Taken";

// Save per day
        prefs.edit()
                .putString("log_" + dateKey + "_" + System.currentTimeMillis(), logEntry)
                .apply();

        Toast.makeText(context,
                medicineName + " marked as Taken ✅",
                Toast.LENGTH_SHORT).show();
    }
}