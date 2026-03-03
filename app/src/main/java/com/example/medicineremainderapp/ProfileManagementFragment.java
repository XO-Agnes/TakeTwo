package com.example.medicineremainderapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class ProfileManagementFragment extends Fragment
{
    SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        View v = inflater.inflate(R.layout.fragment_profile_management, container, false);

        prefs = requireActivity().getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        LinearLayout containerLayout = v.findViewById(R.id.profileContainer);

        Button btnEditSlots = v.findViewById(R.id.btnEditSlots);

        btnEditSlots.setOnClickListener(view ->
        {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new SlotTimingFragment())
                    .addToBackStack(null)
                    .commit();
        });

        Button btnAdd = v.findViewById(R.id.btnAddProfile);

        btnAdd.setOnClickListener(view ->
        {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new ProfileFragment())
                    .addToBackStack(null)
                    .commit();
        });

        int userCount = prefs.getInt("userCount", 0);
        int activeUser = prefs.getInt("activeUser", 0);

        if(userCount >= 5)
            btnAdd.setVisibility(View.GONE);

        if(userCount == 0)
        {
            TextView tv = new TextView(getContext());
            tv.setText("No profiles created yet.");
            tv.setTextSize(16);
            containerLayout.addView(tv);
            return v;
        }

        for(int i = 0; i < userCount; i++)
        {
            final int index = i;

            String name = prefs.getString("user_" + index + "_name", "User " + index);

            TextView tv = new TextView(getContext());
            tv.setText("👤 " + name + (index == activeUser ? " (Active)" : ""));
            tv.setTextSize(18);
            tv.setPadding(0, 20, 0, 10);

            Button switchBtn = new Button(getContext());
            switchBtn.setText("Switch to " + name);

            switchBtn.setOnClickListener(view ->
            {
                prefs.edit().putInt("activeUser", index).apply();
                requireActivity().recreate();
            });

            Button editBtn = new Button(getContext());
            editBtn.setText("Edit " + name);

            editBtn.setOnClickListener(view ->
            {
                Bundle bundle = new Bundle();
                bundle.putInt("editIndex", index);

                ProfileFragment fragment = new ProfileFragment();
                fragment.setArguments(bundle);

                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, fragment)
                        .addToBackStack(null)
                        .commit();
            });

            Button deleteBtn = new Button(getContext());
            deleteBtn.setText("Delete " + name);

            deleteBtn.setOnClickListener(view ->
            {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Profile")
                        .setMessage("Are you sure you want to delete " + name + "?")
                        .setPositiveButton("Delete", (dialog, which) ->
                        {
                            deleteUser(index);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            containerLayout.addView(tv);
            containerLayout.addView(switchBtn);
            containerLayout.addView(editBtn);
            containerLayout.addView(deleteBtn);
        }

        return v;
    }

    private void deleteUser(int index)
    {
        SharedPreferences.Editor e = prefs.edit();

        int userCount = prefs.getInt("userCount", 0);
        int active = prefs.getInt("activeUser", 0);

        for(int j = index; j < userCount - 1; j++)
        {
            e.putString("user_" + j + "_name",
                    prefs.getString("user_" + (j + 1) + "_name", ""));

            for(String slot : new String[]{"morning","afternoon","evening","night"})
            {
                e.putBoolean("user_" + j + "_" + slot,
                        prefs.getBoolean("user_" + (j + 1) + "_" + slot, false));

                e.putString("user_" + j + "_" + slot + "_med",
                        prefs.getString("user_" + (j + 1) + "_" + slot + "_med", ""));
            }
        }

        int last = userCount - 1;

        e.remove("user_" + last + "_name");

        for(String slot : new String[]{"morning","afternoon","evening","night"})
        {
            e.remove("user_" + last + "_" + slot);
            e.remove("user_" + last + "_" + slot + "_med");
        }

        e.putInt("userCount", userCount - 1);

        if(active == index)
            e.putInt("activeUser", 0);
        else if(active > index)
            e.putInt("activeUser", active - 1);

        e.apply();

        requireActivity().recreate();
    }
}