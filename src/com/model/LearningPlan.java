package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class LearningPlan implements Identifiable {
    private int id;
    private int userId;
    private String title;
    private String createdAt;

    public LearningPlan() {
    }

    public LearningPlan(int id, int userId, String title, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.createdAt = createdAt;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("plan_id", id);
        map.put("user_id", userId);
        map.put("title", title);
        map.put("created_at", createdAt);
        return map;
    }
}
