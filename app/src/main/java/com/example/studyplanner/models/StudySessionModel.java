package com.example.studyplanner.models;

import java.io.Serializable;

public class StudySessionModel implements Serializable {
    private String id;
    private String subject;
    private int durationMinutes;
    private long timestamp;

    public StudySessionModel() {}

    public StudySessionModel(String id, String subject, int durationMinutes, long timestamp) {
        this.id = id;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
