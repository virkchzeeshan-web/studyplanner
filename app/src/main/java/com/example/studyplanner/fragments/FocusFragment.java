package com.example.studyplanner.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyplanner.R;
import com.example.studyplanner.StudyLogActivity;
import com.example.studyplanner.models.StudySessionModel;
import com.example.studyplanner.utils.SessionRepository;
import com.google.android.material.chip.Chip;

import java.util.List;
import java.util.Locale;

public class FocusFragment extends Fragment {

    private TextView tvTimerCountdown, tvTimerStatus, tvTodayMinutes, tvViewHistory, tvTimerSubject;
    private Button btnResetTimer, btnStartPauseTimer;
    private Chip chipTest1Min;

    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 25 * 60 * 1000L;
    private boolean timerRunning = false;
    private boolean isTestMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_focus, container, false);

        tvTimerCountdown = view.findViewById(R.id.tvTimerCountdown);
        tvTimerStatus = view.findViewById(R.id.tvTimerStatus);
        tvTodayMinutes = view.findViewById(R.id.tvTodayMinutes);
        tvViewHistory = view.findViewById(R.id.tvViewHistory);
        tvTimerSubject = view.findViewById(R.id.tvTimerSubject);
        btnResetTimer = view.findViewById(R.id.btnResetTimer);
        btnStartPauseTimer = view.findViewById(R.id.btnStartPauseTimer);
        chipTest1Min = view.findViewById(R.id.chipTest1Min);

        updateCountDownText();

        btnStartPauseTimer.setOnClickListener(v -> {
            if (timerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnResetTimer.setOnClickListener(v -> resetTimer());

        chipTest1Min.setOnClickListener(v -> {
            if (timerRunning) {
                countDownTimer.cancel();
                timerRunning = false;
            }
            isTestMode = !isTestMode;
            timeLeftInMillis = isTestMode ? 60 * 1000L : 25 * 60 * 1000L;
            chipTest1Min.setText(isTestMode ? "⚡ Test Mode Active (1m)" : "⚡ Test 1 Min");
            updateCountDownText();
        });

        tvViewHistory.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), StudyLogActivity.class));
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateTodaySummary();
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                timerRunning = false;
                btnStartPauseTimer.setText("Start Focus");
                tvTimerStatus.setText("Session Completed!");
                
                // Log session
                int duration = isTestMode ? 1 : 25;
                SessionRepository.addSession(requireContext(), new StudySessionModel(null, tvTimerSubject.getText().toString(), duration, System.currentTimeMillis()));
                updateTodaySummary();
            }
        }.start();

        timerRunning = true;
        btnStartPauseTimer.setText("Pause");
        tvTimerStatus.setText("Focusing in progress...");
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        timerRunning = false;
        btnStartPauseTimer.setText("Resume");
        tvTimerStatus.setText("Paused");
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        timerRunning = false;
        timeLeftInMillis = isTestMode ? 60 * 1000L : 25 * 60 * 1000L;
        updateCountDownText();
        btnStartPauseTimer.setText("Start Focus");
        tvTimerStatus.setText("Ready to focus");
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimerCountdown.setText(timeFormatted);
    }

    private void updateTodaySummary() {
        List<StudySessionModel> sessions = SessionRepository.getSessions(requireContext());
        int totalMins = sessions.stream().mapToInt(StudySessionModel::getDurationMinutes).sum();
        tvTodayMinutes.setText(totalMins + " mins focused total");
    }
}
