package com.example.studyplanner.models;

import java.io.Serializable;

public class TaskModel implements Serializable {
    private String id;
    private String title;
    private String description;
    private String subject;
    private long dueDate;
    private String priority; // "Low", "Medium", "High"
    private boolean isCompleted;
    private long createdAt;

    public TaskModel() {
        this.createdAt = System.currentTimeMillis();
    }

    public TaskModel(String id, String title, String description, String subject, long dueDate, String priority, boolean isCompleted) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.isCompleted = isCompleted;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
