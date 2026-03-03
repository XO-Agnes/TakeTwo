package com.example.medicineremainderapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment
{
    EditText etName;
    CheckBox cbMorning, cbAfternoon, cbEvening, cbNight;
    View layoutMorningMed, layoutAfternoonMed, layoutEveningMed, layoutNightMed;
    EditText etMorningMed, etAfternoonMed, etEveningMed, etNightMed;
    Button btnCreate;

    int editIndex = -1;
    boolean isEditMode = false;

    SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState)
    {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        etName = v.findViewById(R.id.etName);

        cbMorning = v.findViewById(R.id.cbMorning);
        cbAfternoon = v.findViewById(R.id.cbAfternoon);
        cbEvening = v.findViewById(R.id.cbEvening);
        cbNight = v.findViewById(R.id.cbNight);

        layoutMorningMed = v.findViewById(R.id.layoutMorningMed);
        layoutAfternoonMed = v.findViewById(R.id.layoutAfternoonMed);
        layoutEveningMed = v.findViewById(R.id.layoutEveningMed);
        layoutNightMed = v.findViewById(R.id.layoutNightMed);

        etMorningMed = v.findViewById(R.id.etMorningMed);
        etAfternoonMed = v.findViewById(R.id.etAfternoonMed);
        etEveningMed = v.findViewById(R.id.etEveningMed);
        etNightMed = v.findViewById(R.id.etNightMed);

        btnCreate = v.findViewById(R.id.btnCreate);

        prefs = requireActivity().getSharedPreferences("MedicinePrefs", Context.MODE_PRIVATE);

        if(getArguments() != null && getArguments().containsKey("editIndex"))
        {
            editIndex = getArguments().getInt("editIndex");
            isEditMode = true;

            loadProfileData();
            btnCreate.setText("Update Profile");
        }



        cbMorning.setOnCheckedChangeListener((b, checked) ->
                layoutMorningMed.setVisibility(checked ? View.VISIBLE : View.GONE));

        cbAfternoon.setOnCheckedChangeListener((b, checked) ->
                layoutAfternoonMed.setVisibility(checked ? View.VISIBLE : View.GONE));

        cbEvening.setOnCheckedChangeListener((b, checked) ->
                layoutEveningMed.setVisibility(checked ? View.VISIBLE : View.GONE));

        cbNight.setOnCheckedChangeListener((b, checked) ->
                layoutNightMed.setVisibility(checked ? View.VISIBLE : View.GONE));

        btnCreate.setOnClickListener(view -> createProfile());

        return v;
    }

    private void loadProfileData()
    {
        String name = prefs.getString("user_" + editIndex + "_name", "");
        etName.setText(name);

        boolean m = prefs.getBoolean("user_" + editIndex + "_morning", false);
        boolean a = prefs.getBoolean("user_" + editIndex + "_afternoon", false);
        boolean e = prefs.getBoolean("user_" + editIndex + "_evening", false);
        boolean n = prefs.getBoolean("user_" + editIndex + "_night", false);

        cbMorning.setChecked(m);
        cbAfternoon.setChecked(a);
        cbEvening.setChecked(e);
        cbNight.setChecked(n);

        if(m)
            etMorningMed.setText(
                    prefs.getString("user_" + editIndex + "_morning_med", "")
            );

        if(a)
            etAfternoonMed.setText(
                    prefs.getString("user_" + editIndex + "_afternoon_med", "")
            );

        if(e)
            etEveningMed.setText(
                    prefs.getString("user_" + editIndex + "_evening_med", "")
            );

        if(n)
            etNightMed.setText(
                    prefs.getString("user_" + editIndex + "_night_med", "")
            );
    }

    private void createProfile()
    {
        String name = etName.getText().toString().trim();

        if(TextUtils.isEmpty(name))
        {
            Toast.makeText(getContext(), "Enter profile name", Toast.LENGTH_SHORT).show();
            return;
        }

        if(!cbMorning.isChecked() && !cbAfternoon.isChecked()
                && !cbEvening.isChecked() && !cbNight.isChecked())
        {
            Toast.makeText(getContext(), "Select at least one slot", Toast.LENGTH_SHORT).show();
            return;
        }

        int userCount = prefs.getInt("userCount", 0);
        int index;

        if(isEditMode)
        {
            index = editIndex;
        }
        else
        {
            if(userCount >= 5)
            {
                Toast.makeText(getContext(), "Maximum 5 users allowed", Toast.LENGTH_SHORT).show();
                return;
            }

            index = userCount;
            prefs.edit().putInt("userCount", userCount + 1).apply();
        }

        prefs.edit().putInt("activeUser", index).apply();

        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("user_" + index + "_name", name);

        editor.putBoolean("user_" + index + "_morning", cbMorning.isChecked());
        editor.putBoolean("user_" + index + "_afternoon", cbAfternoon.isChecked());
        editor.putBoolean("user_" + index + "_evening", cbEvening.isChecked());
        editor.putBoolean("user_" + index + "_night", cbNight.isChecked());

        if(cbMorning.isChecked())
        {
            String med = etMorningMed.getText().toString().trim();
            editor.putString("user_" + index + "_morning_med",
                    med.isEmpty() ? "Medicine" : med);
        }

        if(cbAfternoon.isChecked())
        {
            String med = etAfternoonMed.getText().toString().trim();
            editor.putString("user_" + index + "_afternoon_med",
                    med.isEmpty() ? "Medicine" : med);
        }

        if(cbEvening.isChecked())
        {
            String med = etEveningMed.getText().toString().trim();
            editor.putString("user_" + index + "_evening_med",
                    med.isEmpty() ? "Medicine" : med);
        }

        if(cbNight.isChecked())
        {
            String med = etNightMed.getText().toString().trim();
            editor.putString("user_" + index + "_night_med",
                    med.isEmpty() ? "Medicine" : med);
        }

        editor.apply();

        Toast.makeText(getContext(),
                isEditMode ? "Profile Updated" : "Profile Created",
                Toast.LENGTH_SHORT).show();

        requireActivity().recreate();
    }
}