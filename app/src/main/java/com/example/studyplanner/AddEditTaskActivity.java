package com.example.studyplanner;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studyplanner.models.TaskModel;
import com.example.studyplanner.utils.SystemBars;
import com.example.studyplanner.utils.TaskRepository;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddEditTaskActivity extends AppCompatActivity {

    private TextInputLayout tilTaskTitle;
    private TextInputEditText etTaskTitle, etTaskDesc;
    private AutoCompleteTextView autoCompleteSubject;
    private ChipGroup chipGroupPriority;
    private Button btnSaveTask;
    private TextView tvAddEditTitle;

    private TaskModel editingTask = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);
        SystemBars.apply(this, true);

        tilTaskTitle = findViewById(R.id.tilTaskTitle);
        etTaskTitle = findViewById(R.id.etTaskTitle);
        etTaskDesc = findViewById(R.id.etTaskDesc);
        autoCompleteSubject = findViewById(R.id.autoCompleteSubject);
        chipGroupPriority = findViewById(R.id.chipGroupPriority);
        btnSaveTask = findViewById(R.id.btnSaveTask);
        tvAddEditTitle = findViewById(R.id.tvAddEditTitle);

        String[] subjects = {"Mathematics", "Physics", "Chemistry", "Computer Science", "Literature", "History"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, subjects);
        autoCompleteSubject.setAdapter(adapter);

        if (getIntent() != null && getIntent().hasExtra("task")) {
            editingTask = (TaskModel) getIntent().getSerializableExtra("task");
            if (editingTask != null) {
                tvAddEditTitle.setText("Edit Task");
                etTaskTitle.setText(editingTask.getTitle());
                etTaskDesc.setText(editingTask.getDescription());
                autoCompleteSubject.setText(editingTask.getSubject(), false);
                if ("High".equalsIgnoreCase(editingTask.getPriority())) {
                    chipGroupPriority.check(R.id.chipHigh);
                } else if ("Low".equalsIgnoreCase(editingTask.getPriority())) {
                    chipGroupPriority.check(R.id.chipLow);
                } else {
                    chipGroupPriority.check(R.id.chipMedium);
                }
                btnSaveTask.setText("Update Task");
            }
        }

        btnSaveTask.setOnClickListener(v -> {
            String title = etTaskTitle.getText() != null ? etTaskTitle.getText().toString().trim() : "";
            String desc = etTaskDesc.getText() != null ? etTaskDesc.getText().toString().trim() : "";
            String subject = autoCompleteSubject.getText() != null ? autoCompleteSubject.getText().toString().trim() : "General";

            if (TextUtils.isEmpty(title)) {
                tilTaskTitle.setError("Enter a task title.");
                return;
            } else {
                tilTaskTitle.setError(null);
            }

            String priority = "Medium";
            int checkedId = chipGroupPriority.getCheckedChipId();
            if (checkedId == R.id.chipHigh) {
                priority = "High";
            } else if (checkedId == R.id.chipLow) {
                priority = "Low";
            }

            if (editingTask != null) {
                editingTask.setTitle(title);
                editingTask.setDescription(desc);
                editingTask.setSubject(subject);
                editingTask.setPriority(priority);
                TaskRepository.updateTask(this, editingTask);
            } else {
                TaskModel newTask = new TaskModel(null, title, desc, subject, System.currentTimeMillis() + 86400000L, priority, false);
                TaskRepository.addTask(this, newTask);
            }

            finish();
        });
    }
}
