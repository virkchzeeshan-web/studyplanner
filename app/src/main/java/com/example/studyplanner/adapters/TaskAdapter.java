package com.example.studyplanner.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyplanner.R;
import com.example.studyplanner.models.TaskModel;
import com.example.studyplanner.utils.DateUtils;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(TaskModel task);
        void onTaskCheckedChange(TaskModel task, boolean isChecked);
    }

    private final List<TaskModel> taskList;
    private final OnTaskClickListener listener;

    public TaskAdapter(List<TaskModel> taskList, OnTaskClickListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskModel task = taskList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(task.getTitle());
        holder.tvSubjectPill.setText(task.getSubject());
        holder.tvDueDate.setText(DateUtils.formatDueDate(task.getDueDate()));

        holder.tvPriorityBadge.setText(task.getPriority());
        if ("High".equalsIgnoreCase(task.getPriority())) {
            holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_badge_high);
            holder.tvPriorityBadge.setTextColor(context.getResources().getColor(R.color.sm_badge_high_text, null));
        } else if ("Low".equalsIgnoreCase(task.getPriority())) {
            holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_badge_low);
            holder.tvPriorityBadge.setTextColor(context.getResources().getColor(R.color.sm_badge_low_text, null));
        } else {
            holder.tvPriorityBadge.setBackgroundResource(R.drawable.bg_badge_medium);
            holder.tvPriorityBadge.setTextColor(context.getResources().getColor(R.color.sm_badge_medium_text, null));
        }

        // Prevent unwanted callbacks during recycling
        holder.cbTask.setOnCheckedChangeListener(null);
        holder.cbTask.setChecked(task.isCompleted());

        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.6f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setAlpha(1.0f);
        }

        holder.cbTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            if (isChecked) {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvTitle.setAlpha(0.6f);
            } else {
                holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                holder.tvTitle.setAlpha(1.0f);
            }
            if (listener != null) {
                listener.onTaskCheckedChange(task, isChecked);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTaskClick(task);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTask;
        TextView tvTitle, tvSubjectPill, tvDueDate, tvPriorityBadge;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTask = itemView.findViewById(R.id.cbTask);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvSubjectPill = itemView.findViewById(R.id.tvSubjectPill);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvPriorityBadge = itemView.findViewById(R.id.tvPriorityBadge);
        }
    }
}
