package com.example.medicineremainderapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ScheduleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        TextView txtTime = findViewById(R.id.txtTime);

        SharedPreferences prefs =
                getSharedPreferences("MedicinePrefs", MODE_PRIVATE);

        int doseCount = prefs.getInt("doseCount", 0);

        if (doseCount == 0) {
            txtTime.setText("No schedule set");
            return;
        }

        int hour = prefs.getInt("doseHour_0", -1);
        int minute = prefs.getInt("doseMinute_0", -1);

        int displayHour = hour % 12;
        if (displayHour == 0) displayHour = 12;
        String amPm = (hour >= 12) ? "PM" : "AM";

        String time =
                String.format("%02d:%02d %s", displayHour, minute, amPm);

        txtTime.setText("Time: " + time);
    }
}