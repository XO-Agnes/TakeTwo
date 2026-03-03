package com.example.medicineremainderapp;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import java.util.Calendar;

import android.os.Build;
import android.provider.Settings;

public class MainActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= 33)
        {
            requestPermissions(
                    new String[]{"android.permission.POST_NOTIFICATIONS"},
                    1
            );
        }

        initializeDefaults();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        SharedPreferences prefs = getSharedPreferences("MedicinePrefs", MODE_PRIVATE);

        int userCount = prefs.getInt("userCount", 0);

        boolean timingsConfigured =
                prefs.contains("slot_morning_hour") &&
                        prefs.contains("slot_afternoon_hour") &&
                        prefs.contains("slot_evening_hour") &&
                        prefs.contains("slot_night_hour");


        if(!timingsConfigured)
        {
            bottomNav.setVisibility(View.GONE);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new SlotTimingFragment())
                    .commit();

            return;
        }

        if(userCount == 0)
        {
            bottomNav.setVisibility(View.GONE);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new ProfileFragment())
                    .commit();

            return;
        }

        bottomNav.setVisibility(View.VISIBLE);

        AlarmScheduler.scheduleAll(this);

        // Load default fragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new NextFragment())
                .commit();

        bottomNav.setOnItemSelectedListener(item -> {

            Fragment selected = null;

            if (item.getItemId() == R.id.nav_next)
                selected = new NextFragment();

            else if (item.getItemId() == R.id.nav_schedule)
                selected = new ScheduleFragment();

            else if (item.getItemId() == R.id.nav_profiles)
                selected = new ProfileManagementFragment();

            else if (item.getItemId() == R.id.nav_status)
                selected = new StatusFragment();

            else if (item.getItemId() == R.id.nav_reset)
                selected = new ResetFragment();

            if (selected != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selected)
                        .commit();
            }

            return true;
        });
    }

    public void scheduleAllAlarms()
    {
        AlarmManager am =
                (AlarmManager) getSystemService(ALARM_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        {
            if (!am.canScheduleExactAlarms())
            {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(i);
                return;
            }
        }

        SharedPreferences p =
                getSharedPreferences("MedicinePrefs", MODE_PRIVATE);

        scheduleSlot("morning",
                p.getInt("slot_morning_hour", 8),
                p.getInt("slot_morning_minute", 0),
                100);

        scheduleSlot("afternoon",
                p.getInt("slot_afternoon_hour", 13),
                p.getInt("slot_afternoon_minute", 0),
                200);

        scheduleSlot("evening",
                p.getInt("slot_evening_hour", 18),
                p.getInt("slot_evening_minute", 0),
                300);

        scheduleSlot("night",
                p.getInt("slot_night_hour", 21),
                p.getInt("slot_night_minute", 0),
                400);
    }

    private void scheduleSlot(String slot, int hour, int minute, int req)
    {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);

        if(cal.before(Calendar.getInstance()))
            cal.add(Calendar.DAY_OF_MONTH, 1);

        Intent i = new Intent(this, ReminderReceiver.class);
        i.putExtra("slot", slot);

        PendingIntent pi = PendingIntent.getBroadcast(
                this,
                req,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am =
                (AlarmManager) getSystemService(ALARM_SERVICE);

        System.out.println("Scheduling " + slot + " at " + hour + ":" + minute);

        am.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                pi
        );
    }

    private void initializeDefaults()
    {
        SharedPreferences prefs = getSharedPreferences("MedicinePrefs", MODE_PRIVATE);

        if(!prefs.contains("userCount"))
        {
            SharedPreferences.Editor editor = prefs.edit();

            editor.putInt("userCount", 0);
            editor.putInt("activeUser", 0);

            editor.apply();
        }
    }
}