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
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyplanner.AddEditTaskActivity;
import com.example.studyplanner.R;
import com.example.studyplanner.TaskDetailActivity;
import com.example.studyplanner.adapters.TaskAdapter;
import com.example.studyplanner.models.TaskModel;
import com.example.studyplanner.models.StudySessionModel;
import com.example.studyplanner.utils.SessionRepository;
import com.example.studyplanner.utils.DateUtils;
import com.example.studyplanner.utils.TaskRepository;

import java.util.List;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvHomeGoalStatus, tvHomePendingCount, tvHomeStudyTime, tvViewAllTasks;
    private Button btnStartFocus;
    private RecyclerView rvHomeTasks;
    private TaskAdapter taskAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvHomeGoalStatus = view.findViewById(R.id.tvHomeGoalStatus);
        tvHomePendingCount = view.findViewById(R.id.tvHomePendingCount);
        tvHomeStudyTime = view.findViewById(R.id.tvHomeStudyTime);
        tvViewAllTasks = view.findViewById(R.id.tvViewAllTasks);
        btnStartFocus = view.findViewById(R.id.btnStartFocus);
        rvHomeTasks = view.findViewById(R.id.rvHomeTasks);

        rvHomeTasks.setLayoutManager(new LinearLayoutManager(requireContext()));

        btnStartFocus.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
            navController.navigate(R.id.focusFragment);
        });

        tvViewAllTasks.setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
            navController.navigate(R.id.tasksFragment);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("studymate_user", Context.MODE_PRIVATE);
        String name = prefs.getString("user_name", "Alex");
        tvGreeting.setText("Hello, " + name + " 👋");

        List<TaskModel> allTasks = TaskRepository.getTasks(requireContext());
        List<TaskModel> pendingTasks = allTasks.stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());

        tvHomePendingCount.setText(String.valueOf(pendingTasks.size()));

        // Study time and daily goal progress
        int dailyGoal = prefs.getInt("daily_goal", 120);
        int studiedMins = SessionRepository.getSessions(requireContext()).stream()
                .filter(s -> DateUtils.isToday(s.getTimestamp()))
                .mapToInt(StudySessionModel::getDurationMinutes)
                .sum();
        tvHomeStudyTime.setText(studiedMins + "m");
        tvHomeGoalStatus.setText(studiedMins + " / " + dailyGoal + " mins today");

        // Next up tasks (up to 3)
        List<TaskModel> nextUp = pendingTasks.stream().limit(3).collect(Collectors.toList());
        taskAdapter = new TaskAdapter(nextUp, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(TaskModel task) {
                Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
                intent.putExtra("task", task);
                startActivity(intent);
            }

            @Override
            public void onTaskCheckedChange(TaskModel task, boolean isChecked) {
                TaskRepository.updateTask(requireContext(), task);
                loadData();
            }
        });
        rvHomeTasks.setAdapter(taskAdapter);
    }
}
