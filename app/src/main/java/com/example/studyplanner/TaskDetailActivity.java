package com.example.studyplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studyplanner.models.TaskModel;
import com.example.studyplanner.utils.ConfirmDialog;
import com.example.studyplanner.utils.DateUtils;
import com.example.studyplanner.utils.SystemBars;
import com.example.studyplanner.utils.TaskRepository;

public class TaskDetailActivity extends AppCompatActivity {

    private TextView tvDetailTitle, tvDetailSubject, tvDetailPriority, tvDetailDesc, tvDetailDue;
    private Button btnToggleComplete, btnEditTask;
    private ImageButton btnDeleteTrash;
    private TaskModel task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);
        SystemBars.apply(this, true);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailSubject = findViewById(R.id.tvDetailSubject);
        tvDetailPriority = findViewById(R.id.tvDetailPriority);
        tvDetailDesc = findViewById(R.id.tvDetailDesc);
        tvDetailDue = findViewById(R.id.tvDetailDue);
        btnToggleComplete = findViewById(R.id.btnToggleComplete);
        btnEditTask = findViewById(R.id.btnEditTask);
        btnDeleteTrash = findViewById(R.id.btnDeleteTrash);

        if (getIntent() != null && getIntent().hasExtra("task")) {
            task = (TaskModel) getIntent().getSerializableExtra("task");
        }

        if (task == null) {
            finish();
            return;
        }

        bindData();

        btnToggleComplete.setOnClickListener(v -> {
            task.setCompleted(!task.isCompleted());
            TaskRepository.updateTask(this, task);
            bindData();
        });

        btnEditTask.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            intent.putExtra("task", task);
            startActivity(intent);
        });

        btnDeleteTrash.setOnClickListener(v -> {
            ConfirmDialog.show(this, "Delete Task", "Are you sure you want to delete this task?", "Delete", true, () -> {
                TaskRepository.deleteTask(this, task.getId());
                finish();
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh task if updated
        if (task != null) {
            for (TaskModel t : TaskRepository.getTasks(this)) {
                if (t.getId().equals(task.getId())) {
                    task = t;
                    break;
                }
            }
            bindData();
        }
    }

    private void bindData() {
        tvDetailTitle.setText(task.getTitle());
        tvDetailSubject.setText(task.getSubject());
        tvDetailPriority.setText(task.getPriority());
        tvDetailDue.setText("Due: " + DateUtils.formatDate(task.getDueDate()));

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            tvDetailDesc.setText(task.getDescription());
        } else {
            tvDetailDesc.setText("No description provided.");
        }

        if (task.isCompleted()) {
            btnToggleComplete.setText("Mark as Pending");
        } else {
            btnToggleComplete.setText("Mark as Done");
        }
    }
}
