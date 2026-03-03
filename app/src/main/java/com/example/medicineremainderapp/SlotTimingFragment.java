package com.example.medicineremainderapp;

import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class SlotTimingFragment extends Fragment
{
    SharedPreferences prefs;

    Button btnMorning, btnAfternoon, btnEvening, btnNight;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        View v = inflater.inflate(R.layout.fragment_slot_timing, container, false);

        prefs = requireActivity().getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        btnMorning = v.findViewById(R.id.btnMorningTime);
        btnAfternoon = v.findViewById(R.id.btnAfternoonTime);
        btnEvening = v.findViewById(R.id.btnEveningTime);
        btnNight = v.findViewById(R.id.btnNightTime);

        loadButtonTexts();

        btnMorning.setOnClickListener(view -> openPicker("morning", btnMorning));
        btnAfternoon.setOnClickListener(view -> openPicker("afternoon", btnAfternoon));
        btnEvening.setOnClickListener(view -> openPicker("evening", btnEvening));
        btnNight.setOnClickListener(view -> openPicker("night", btnNight));

        Button btnContinue = v.findViewById(R.id.btnContinue);

        btnContinue.setOnClickListener(view ->
        {
            if(allConfigured())
            {
                requireActivity().recreate();
            }
        });

        ((MainActivity)getActivity()).scheduleAllAlarms();

        return v;
    }

    private boolean allConfigured()
    {
        return prefs.contains("slot_morning_hour") &&
                prefs.contains("slot_afternoon_hour") &&
                prefs.contains("slot_evening_hour") &&
                prefs.contains("slot_night_hour");
    }

    private void openPicker(String slot, Button button)
    {
        Calendar cal = Calendar.getInstance();

        int hour = prefs.getInt("slot_" + slot + "_hour", cal.get(Calendar.HOUR_OF_DAY));
        int minute = prefs.getInt("slot_" + slot + "_minute", cal.get(Calendar.MINUTE));

        TimePickerDialog dialog = new TimePickerDialog(
                getContext(),
                (view, h, m) ->
                {
                    prefs.edit()
                            .putInt("slot_" + slot + "_hour", h)
                            .putInt("slot_" + slot + "_minute", m)
                            .apply();

                    button.setText(format(slot, h, m));
                },
                hour,
                minute,
                false
        );

        dialog.show();
    }

    private void loadButtonTexts()
    {
        setText("morning", btnMorning);
        setText("afternoon", btnAfternoon);
        setText("evening", btnEvening);
        setText("night", btnNight);
    }

    private void setText(String slot, Button button)
    {
        if(prefs.contains("slot_" + slot + "_hour"))
        {
            int h = prefs.getInt("slot_" + slot + "_hour", 0);
            int m = prefs.getInt("slot_" + slot + "_minute", 0);
            button.setText(format(slot, h, m));
        }
    }

    private String format(String slot, int hour, int minute)
    {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        String time = sdf.format(cal.getTime());

        String emoji = "";

        switch(slot)
        {
            case "morning": emoji = "🌅 "; break;
            case "afternoon": emoji = "🌤 "; break;
            case "evening": emoji = "🌇 "; break;
            case "night": emoji = "🌙 "; break;
        }

        return emoji + capitalize(slot) + " – " + time;
    }

    private String capitalize(String text)
    {
        return text.substring(0,1).toUpperCase() + text.substring(1);
    }
}