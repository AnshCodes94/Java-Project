package com.model;

public class LearningPlan {
    private int planId;
    private int userId;
    private String title;
    private String createdAt;

    public LearningPlan() {
    }

    public LearningPlan(int planId, int userId, String title, String createdAt) {
        this.planId = planId;
        this.userId = userId;
        this.title = title;
        this.createdAt = createdAt;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "{planId = " + planId + ", userId = " + userId
                + ", title = " + title + ", createdAt = " + createdAt + "}";
    }
}