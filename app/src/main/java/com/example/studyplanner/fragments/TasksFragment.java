package com.example.studyplanner.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyplanner.AddEditTaskActivity;
import com.example.studyplanner.R;
import com.example.studyplanner.TaskDetailActivity;
import com.example.studyplanner.adapters.TaskAdapter;
import com.example.studyplanner.models.TaskModel;
import com.example.studyplanner.utils.TaskRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TasksFragment extends Fragment {

    private TextInputEditText etSearchTask;
    private ChipGroup chipGroupFilter;
    private Button btnSort;
    private TextView tvTaskCount, tvEmptyTasks;
    private RecyclerView rvTasks;
    private List<TaskModel> taskList = new ArrayList<>();
    private List<TaskModel> displayedList = new ArrayList<>();
    private TaskAdapter taskAdapter;
    private String currentFilter = "All";
    private String currentSearch = "";
    private String currentSort = "Due Date";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tasks, container, false);

        etSearchTask = view.findViewById(R.id.etSearchTask);
        chipGroupFilter = view.findViewById(R.id.chipGroupFilter);
        btnSort = view.findViewById(R.id.btnSort);
        tvTaskCount = view.findViewById(R.id.tvTaskCount);
        tvEmptyTasks = view.findViewById(R.id.tvEmptyTasks);
        rvTasks = view.findViewById(R.id.rvTasks);

        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));

        taskAdapter = new TaskAdapter(displayedList, new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(TaskModel task) {
                Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
                intent.putExtra("task", task);
                startActivity(intent);
            }

            @Override
            public void onTaskCheckedChange(TaskModel task, boolean isChecked) {
                TaskRepository.updateTask(requireContext(), task);
                filterAndSortTasks();
            }
        });
        rvTasks.setAdapter(taskAdapter);

        etSearchTask.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString().toLowerCase();
                filterAndSortTasks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipPending) {
                currentFilter = "Pending";
            } else if (checkedId == R.id.chipDone) {
                currentFilter = "Done";
            } else {
                currentFilter = "All";
            }
            filterAndSortTasks();
        });

        btnSort.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(requireContext(), btnSort);
            popup.getMenu().add("Due Date");
            popup.getMenu().add("Priority");
            popup.getMenu().add("Title");
            popup.setOnMenuItemClickListener(item -> {
                currentSort = item.getTitle().toString();
                btnSort.setText(currentSort);
                filterAndSortTasks();
                return true;
            });
            popup.show();
        });

        // Setup FAB in MainActivity
        View fab = requireActivity().findViewById(R.id.fab);
        if (fab != null) {
            fab.setOnClickListener(v -> {
                startActivity(new Intent(requireContext(), AddEditTaskActivity.class));
            });
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        taskList = TaskRepository.getTasks(requireContext());
        filterAndSortTasks();
    }

    private void filterAndSortTasks() {
        List<TaskModel> filtered = taskList.stream().filter(t -> {
            boolean matchesSearch = currentSearch.isEmpty() ||
                    t.getTitle().toLowerCase().contains(currentSearch) ||
                    t.getSubject().toLowerCase().contains(currentSearch);

            boolean matchesFilter = true;
            if ("Pending".equals(currentFilter)) {
                matchesFilter = !t.isCompleted();
            } else if ("Done".equals(currentFilter)) {
                matchesFilter = t.isCompleted();
            }
            return matchesSearch && matchesFilter;
        }).collect(Collectors.toList());

        // Sort
        if ("Priority".equals(currentSort)) {
            filtered.sort((a, b) -> {
                int scoreA = getPriorityScore(a.getPriority());
                int scoreB = getPriorityScore(b.getPriority());
                return Integer.compare(scoreB, scoreA); // High first
            });
        } else if ("Title".equals(currentSort)) {
            filtered.sort(Comparator.comparing(TaskModel::getTitle));
        } else {
            filtered.sort(Comparator.comparingLong(TaskModel::getDueDate));
        }

        displayedList.clear();
        displayedList.addAll(filtered);
        taskAdapter.notifyDataSetChanged();

        tvTaskCount.setText(displayedList.size() + " TASKS");
        if (displayedList.isEmpty()) {
            tvEmptyTasks.setVisibility(View.VISIBLE);
            rvTasks.setVisibility(View.GONE);
        } else {
            tvEmptyTasks.setVisibility(View.GONE);
            rvTasks.setVisibility(View.VISIBLE);
        }
    }

    private int getPriorityScore(String priority) {
        if ("High".equalsIgnoreCase(priority)) return 3;
        if ("Medium".equalsIgnoreCase(priority)) return 2;
        return 1;
    }
}
