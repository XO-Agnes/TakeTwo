package com.example.medicineremainderapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class NextFragment extends Fragment {

    private TextView txtNextMedicine;
    private TextView txtNextTimer;
    private TextView txtNextTime;

    private CountDownTimer countDownTimer;
    private SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_next, container, false);

        txtNextMedicine = view.findViewById(R.id.txtNextMedicine);
        txtNextTimer = view.findViewById(R.id.txtNextTimer);
        txtNextTime = view.findViewById(R.id.txtNextTime);

        prefs = requireActivity().getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        startCountdown();

        return view;
    }

    private void startCountdown() {

        if(countDownTimer != null)
            countDownTimer.cancel();

        int userCount = prefs.getInt("userCount", 0);

        if(userCount == 0)
            return;

        int activeUser = prefs.getInt("activeUser", 0);

        Calendar now = Calendar.getInstance();
        Calendar nextSlot = null;

        String nextSlotName = "";
        String nextMedicine = "";

        String[] slots = {"morning", "afternoon", "evening", "night"};

        for(String slot : slots)
        {
            if(prefs.getBoolean("user_" + activeUser + "_" + slot, false))
            {
                int hour = prefs.getInt("slot_" + slot + "_hour", 0);
                int minute = prefs.getInt("slot_" + slot + "_minute", 0);

                Calendar c = Calendar.getInstance();
                c.set(Calendar.HOUR_OF_DAY, hour);
                c.set(Calendar.MINUTE, minute);
                c.set(Calendar.SECOND, 0);

                if(c.after(now))
                {
                    nextSlot = c;
                    nextSlotName = slot;
                    break;
                }
            }
        }

        if(nextSlot == null)
        {
            for(String slot : slots)
            {
                if(prefs.getBoolean("user_" + activeUser + "_" + slot, false))
                {
                    int hour = prefs.getInt("slot_" + slot + "_hour", 0);
                    int minute = prefs.getInt("slot_" + slot + "_minute", 0);

                    Calendar c = Calendar.getInstance();
                    c.add(Calendar.DAY_OF_MONTH, 1);
                    c.set(Calendar.HOUR_OF_DAY, hour);
                    c.set(Calendar.MINUTE, minute);
                    c.set(Calendar.SECOND, 0);

                    nextSlot = c;
                    nextSlotName = slot;
                    break;
                }
            }
        }

        if(nextSlot == null)
        {
            txtNextMedicine.setText("No slots selected");
            txtNextTime.setText("");
            txtNextTimer.setText("");
            return;
        }

        nextMedicine = prefs.getString(
                "user_" + activeUser + "_" + nextSlotName + "_med",
                "Medicine"
        );

        txtNextMedicine.setText("💊 " + capitalize(nextSlotName) + " - " + nextMedicine);

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        txtNextTime.setText("⏰ Scheduled at " + sdf.format(nextSlot.getTime()));

        long millisLeft = nextSlot.getTimeInMillis() - now.getTimeInMillis();

        countDownTimer = new CountDownTimer(millisLeft, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                long totalSec = millisUntilFinished / 1000;

                long hrs = totalSec / 3600;
                long min = (totalSec % 3600) / 60;
                long sec = totalSec % 60;

                txtNextTimer.setText(
                        String.format("⏳ %02d hrs : %02d min : %02d sec",
                                hrs, min, sec)
                );
            }

            @Override
            public void onFinish() {
                startCountdown();
            }

        }.start();
    }

    private String capitalize(String text)
    {
        return text.substring(0,1).toUpperCase() + text.substring(1);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(countDownTimer != null)
            countDownTimer.cancel();
    }
}