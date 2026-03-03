package com.example.medicineremainderapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class ResetFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reset, container, false);

        Button btnReset = view.findViewById(R.id.btnResetDevice);

        btnReset.setOnClickListener(v -> resetEverything());

        return view;
    }

    private void resetEverything() {

        Context context = requireContext();

        SharedPreferences prefs =
                context.getSharedPreferences("MedicinePrefs", 0);

        int doseCount = prefs.getInt("doseCount", 0);

        AlarmManager am =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        for (int i = 0; i < doseCount; i++) {

            Intent intent = new Intent(context, ReminderReceiver.class);

            PendingIntent pi = PendingIntent.getBroadcast(
                    context,
                    i,
                    intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
            );

            if (pi != null && am != null) {
                am.cancel(pi);
            }
        }

        prefs.edit().clear().apply();
        requireActivity().recreate();

        Toast.makeText(context,
                "All schedules cleared",
                Toast.LENGTH_SHORT).show();

// Reload Home fragment
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, new NextFragment())
                .commit();
    }
}