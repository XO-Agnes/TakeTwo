package com.example.medicineremainderapp;

import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder>
{
    ArrayList<ScheduleItem> list;
    SharedPreferences prefs;

    public ScheduleAdapter(ArrayList<ScheduleItem> l, SharedPreferences p)
    {
        list = l;
        prefs = p;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_schedule, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position)
    {
        ScheduleItem item = list.get(position);

        holder.slotName.setText(getSlotEmoji(item.slot) + " " + capitalize(item.slot));
        holder.medicine.setText("💊 " + item.medicine);
        holder.time.setText("⏰ " + item.time);

        holder.switchTaken.setOnCheckedChangeListener(null);
        holder.switchTaken.setChecked(item.taken);

        holder.switchTaken.setEnabled(item.enabled);

        holder.switchTaken.setOnCheckedChangeListener((buttonView, isChecked) -> {

            int activeUser = prefs.getInt("activeUser", 0);
            String todayKey = getTodayKey();

            String key = "log_" + activeUser + "_" + todayKey + "_" + item.slot;

            if(isChecked)
                prefs.edit().putBoolean(key, true).apply();
            else
                prefs.edit().remove(key).apply();
        });
    }

    @Override
    public int getItemCount()
    {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder
    {
        TextView slotName, medicine, time;
        Switch switchTaken;

        ViewHolder(View itemView)
        {
            super(itemView);

            slotName = itemView.findViewById(R.id.txtDoseNumber);
            medicine = itemView.findViewById(R.id.txtMedicineName);
            time = itemView.findViewById(R.id.txtTime);
            switchTaken = itemView.findViewById(R.id.switchTaken);
        }
    }

    private String getSlotEmoji(String slot)
    {
        switch(slot)
        {
            case "morning": return "🌅";
            case "afternoon": return "🌤";
            case "evening": return "🌇";
            case "night": return "🌙";
        }
        return "";
    }

    private String capitalize(String text)
    {
        return text.substring(0,1).toUpperCase() + text.substring(1);
    }

    private String getTodayKey()
    {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.YEAR) + "_" +
                (c.get(Calendar.MONTH)+1) + "_" +
                c.get(Calendar.DAY_OF_MONTH);
    }
}