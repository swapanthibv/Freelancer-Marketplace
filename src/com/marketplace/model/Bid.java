package com.marketplace.model;

import java.sql.Timestamp;

public class Bid {
    private int id;
    private int projectId;
    private int freelancerId;
    private String proposal;
    private double amount;
    private String timeline;
    private String status;
    private Timestamp createdAt;

    public Bid() {}

    public Bid(int id, int projectId, int freelancerId, String proposal, double amount, String timeline, String status, Timestamp createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.freelancerId = freelancerId;
        this.proposal = proposal;
        this.amount = amount;
        this.timeline = timeline;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getFreelancerId() { return freelancerId; }
    public void setFreelancerId(int freelancerId) { this.freelancerId = freelancerId; }
    public String getProposal() { return proposal; }
    public void setProposal(String proposal) { this.proposal = proposal; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getTimeline() { return timeline; }
    public void setTimeline(String timeline) { this.timeline = timeline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
