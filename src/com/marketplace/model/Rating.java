package com.marketplace.model;

import java.sql.Timestamp;

public class Rating {
    private int id;
    private int projectId;
    private int raterId;
    private int rateeId;
    private int score;
    private String feedback;
    private Timestamp createdAt;

    public Rating() {}

    public Rating(int id, int projectId, int raterId, int rateeId, int score, String feedback, Timestamp createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.raterId = raterId;
        this.rateeId = rateeId;
        this.score = score;
        this.feedback = feedback;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getRaterId() { return raterId; }
    public void setRaterId(int raterId) { this.raterId = raterId; }
    public int getRateeId() { return rateeId; }
    public void setRateeId(int rateeId) { this.rateeId = rateeId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
