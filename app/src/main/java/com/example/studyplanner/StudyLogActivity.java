package com.example.studyplanner;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyplanner.adapters.StudyLogAdapter;
import com.example.studyplanner.models.StudySessionModel;
import com.example.studyplanner.utils.SessionRepository;
import com.example.studyplanner.utils.SystemBars;

import java.util.List;

public class StudyLogActivity extends AppCompatActivity {

    private TextView tvTotalHistoryMinutes;
    private RecyclerView rvStudyLog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_log);
        SystemBars.apply(this, true);

        tvTotalHistoryMinutes = findViewById(R.id.tvTotalHistoryMinutes);
        rvStudyLog = findViewById(R.id.rvStudyLog);

        rvStudyLog.setLayoutManager(new LinearLayoutManager(this));

        List<StudySessionModel> sessions = SessionRepository.getSessions(this);
        int total = sessions.stream().mapToInt(StudySessionModel::getDurationMinutes).sum();
        tvTotalHistoryMinutes.setText(total + " mins");

        StudyLogAdapter adapter = new StudyLogAdapter(sessions);
        rvStudyLog.setAdapter(adapter);
    }
}
