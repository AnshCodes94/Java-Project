package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Notification implements Identifiable {
    private int id;
    private int userId;
    private String message;
    private String link;
    private boolean read;
    private String createdAt;

    public Notification() {
    }

    public Notification(int id, int userId, String message, String link, boolean read, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.link = link;
        this.read = read;
        this.createdAt = createdAt;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("notification_id", id);
        map.put("user_id", userId);
        map.put("message", message);
        map.put("link", link);
        map.put("is_read", read);
        map.put("created_at", createdAt);
        return map;
    }
}
