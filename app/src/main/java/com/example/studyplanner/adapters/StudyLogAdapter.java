package com.example.studyplanner.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyplanner.R;
import com.example.studyplanner.models.StudySessionModel;
import com.example.studyplanner.utils.DateUtils;

import java.util.List;

public class StudyLogAdapter extends RecyclerView.Adapter<StudyLogAdapter.SessionViewHolder> {

    private final List<StudySessionModel> sessionList;

    public StudyLogAdapter(List<StudySessionModel> sessionList) {
        this.sessionList = sessionList;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_study_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        StudySessionModel session = sessionList.get(position);
        holder.tvSubject.setText(session.getSubject());
        holder.tvDuration.setText(session.getDurationMinutes() + " mins");
        holder.tvDate.setText(DateUtils.formatDate(session.getTimestamp()) + " • " + DateUtils.formatTime(session.getTimestamp()));
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    static class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvDuration, tvDate;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSessionSubject);
            tvDuration = itemView.findViewById(R.id.tvSessionDuration);
            tvDate = itemView.findViewById(R.id.tvSessionDate);
        }
    }
}
