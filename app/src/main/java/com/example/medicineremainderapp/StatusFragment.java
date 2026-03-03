package com.example.medicineremainderapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class StatusFragment extends Fragment
{
    RecyclerView recycler;
    SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        View v = inflater.inflate(R.layout.fragment_status, container, false);

        recycler = v.findViewById(R.id.recyclerStatus);
        prefs = requireActivity().getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));

        loadHistory();

        return v;
    }

    @Override
    public void onResume()
    {
        super.onResume();
        loadHistory();
    }

    private void loadHistory()
    {
        ArrayList<StatusItem> list = new ArrayList<>();

        int activeUser = prefs.getInt("activeUser", 0);

        String[] slots = {"morning","afternoon","evening","night"};

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());

        for(int d = 0; d < 30; d++)
        {
            String dateTitle = sdf.format(cal.getTime());
            list.add(new StatusItem(StatusItem.TYPE_HEADER, dateTitle, null, null));

            String dateKey = cal.get(Calendar.YEAR) + "_" +
                    (cal.get(Calendar.MONTH)+1) + "_" +
                    cal.get(Calendar.DAY_OF_MONTH);

            for(String slot : slots)
            {
                if(prefs.getBoolean("user_" + activeUser + "_" + slot, false))
                {
                    String logKey = "log_" + activeUser + "_" + dateKey + "_" + slot;

                    String status;

                    if(prefs.contains(logKey))
                    {
                        status = "✅ Taken";
                    }
                    else
                    {
                        if(isFutureSlot(cal, slot))
                            status = "—";
                        else
                            status = "❌ Not Taken";
                    }

                    list.add(new StatusItem(StatusItem.TYPE_SLOT,
                            null,
                            slot,
                            status));
                }
            }

            cal.add(Calendar.DAY_OF_MONTH, -1);
        }

        recycler.setAdapter(new StatusAdapter(list));
    }

    private boolean isFutureSlot(Calendar date, String slot)
    {
        Calendar today = Calendar.getInstance();

        if(date.get(Calendar.YEAR) != today.get(Calendar.YEAR) ||
                date.get(Calendar.DAY_OF_YEAR) != today.get(Calendar.DAY_OF_YEAR))
            return false;

        int hour = prefs.getInt("slot_" + slot + "_hour", 0);
        int minute = prefs.getInt("slot_" + slot + "_minute", 0);

        Calendar slotTime = Calendar.getInstance();
        slotTime.set(Calendar.HOUR_OF_DAY, hour);
        slotTime.set(Calendar.MINUTE, minute);
        slotTime.set(Calendar.SECOND, 0);

        return today.before(slotTime);
    }
}