package com.example.medicineremainderapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleFragment extends Fragment
{
    RecyclerView recycler;
    SharedPreferences prefs;
    TextView txtEmpty;
    ArrayList<ScheduleItem> list = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        View v = inflater.inflate(R.layout.fragment_schedule, container, false);

        recycler = v.findViewById(R.id.recyclerSchedule);

        txtEmpty = v.findViewById(R.id.txtEmpty);

        prefs = requireActivity().getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));

        loadSchedule();

        return v;
    }

    @Override
    public void onResume()
    {
        super.onResume();
        loadSchedule();
    }

    private void loadSchedule()
    {
        list.clear();

        int activeUser = prefs.getInt("activeUser", 0);

        String[] slots = {"morning","afternoon","evening","night"};

        Calendar now = Calendar.getInstance();
        String todayKey = getTodayKey();

        for(String slot : slots)
        {
            if(prefs.getBoolean("user_" + activeUser + "_" + slot, false))
            {
                int hour = prefs.getInt("slot_" + slot + "_hour", 0);
                int minute = prefs.getInt("slot_" + slot + "_minute", 0);

                String medicine = prefs.getString(
                        "user_" + activeUser + "_" + slot + "_med",
                        "Medicine"
                );

                Calendar slotTime = Calendar.getInstance();
                slotTime.set(Calendar.HOUR_OF_DAY, hour);
                slotTime.set(Calendar.MINUTE, minute);
                slotTime.set(Calendar.SECOND, 0);

                boolean taken = prefs.getBoolean(
                        "log_" + activeUser + "_" + todayKey + "_" + slot,
                        false
                );

                Calendar lockTime = (Calendar) slotTime.clone();
                lockTime.add(Calendar.HOUR_OF_DAY, 1);

                boolean enabled = now.after(slotTime) && now.before(lockTime);

                String formattedTime = formatTime(hour, minute);

                list.add(new ScheduleItem(slot, formattedTime, medicine, taken, enabled));
            }
        }

        if(list.isEmpty())
        {
            txtEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
            return;
        }

        txtEmpty.setVisibility(View.GONE);
        recycler.setVisibility(View.VISIBLE);

        recycler.setAdapter(new ScheduleAdapter(list, prefs));
    }

    private String formatTime(int hour, int minute)
    {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return sdf.format(cal.getTime());
    }

    private String getTodayKey()
    {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR) + "_" +
                (c.get(Calendar.MONTH)+1) + "_" +
                c.get(Calendar.DAY_OF_MONTH);
    }
}