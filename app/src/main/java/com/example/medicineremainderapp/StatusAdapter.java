package com.example.medicineremainderapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class StatusAdapter extends RecyclerView.Adapter<StatusAdapter.ViewHolder>
{
    ArrayList<StatusItem> list;

    public StatusAdapter(ArrayList<StatusItem> l)
    {
        list = l;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_status, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position)
    {
        StatusItem item = list.get(position);

        if(item.type == StatusItem.TYPE_HEADER)
        {
            holder.txtHeader.setVisibility(View.VISIBLE);
            holder.layoutSlotRow.setVisibility(View.GONE);

            holder.txtHeader.setText(item.title);
        }
        else
        {
            holder.txtHeader.setVisibility(View.GONE);
            holder.layoutSlotRow.setVisibility(View.VISIBLE);

            holder.txtSlot.setText(getSlotEmoji(item.slot) + " " + capitalize(item.slot));
            holder.txtStatus.setText(item.status);
        }
    }

    @Override
    public int getItemCount()
    {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder
    {
        TextView txtHeader, txtSlot, txtStatus;
        View layoutSlotRow;

        ViewHolder(View itemView)
        {
            super(itemView);

            txtHeader = itemView.findViewById(R.id.txtHeader);
            txtSlot = itemView.findViewById(R.id.txtSlot);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            layoutSlotRow = itemView.findViewById(R.id.layoutSlotRow);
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
}