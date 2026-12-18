package com.example.studyplanner.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.studyplanner.LoginActivity;
import com.example.studyplanner.R;
import com.example.studyplanner.utils.ConfirmDialog;
import com.google.android.material.slider.Slider;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileEmail, tvGoalValue;
    private Slider sliderDailyGoal;
    private SwitchMaterial switchDarkMode;
    private Button btnEditName, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvGoalValue = view.findViewById(R.id.tvGoalValue);
        sliderDailyGoal = view.findViewById(R.id.sliderDailyGoal);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        btnEditName = view.findViewById(R.id.btnEditName);
        btnLogout = view.findViewById(R.id.btnLogout);

        SharedPreferences prefs = requireContext().getSharedPreferences("studymate_user", Context.MODE_PRIVATE);
        String name = prefs.getString("user_name", "Alex Student");
        String email = prefs.getString("user_email", "alex.student@example.com");
        int goal = prefs.getInt("daily_goal", 120);

        tvProfileName.setText(name);
        tvProfileEmail.setText(email);
        sliderDailyGoal.setValue(goal);
        tvGoalValue.setText(goal + " mins");

        boolean isDark = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES;
        switchDarkMode.setChecked(isDark);

        sliderDailyGoal.addOnChangeListener((slider, value, fromUser) -> {
            int val = (int) value;
            tvGoalValue.setText(val + " mins");
            prefs.edit().putInt("daily_goal", val).apply();
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnEditName.setOnClickListener(v -> {
            // Simple edit name dialog or prompt
            ConfirmDialog.show(requireContext(), "Edit Profile Name", "Name editing is enabled.", "Save", false, () -> {
                prefs.edit().putString("user_name", "Alex Student (Updated)").apply();
                tvProfileName.setText("Alex Student (Updated)");
            });
        });

        btnLogout.setOnClickListener(v -> {
            ConfirmDialog.show(requireContext(), "Log Out", "Are you sure you want to log out of StudyMate?", "Log Out", true, () -> {
                prefs.edit().putBoolean("is_logged_in", false).apply();
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        });

        return view;
    }
}
