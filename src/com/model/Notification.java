package com.model;

public class Notification {
    private int notificationId;
    private int userId;
    private String message;
    private String link;
    private boolean isRead;
    private String createdAt;

    public Notification() {
    }

    public Notification(int notificationId, int userId, String message, String link, boolean isRead, String createdAt) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.message = message;
        this.link = link;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "{notificationId = " + notificationId + ", message = " + message
                + ", isRead = " + isRead + ", createdAt = " + createdAt + "}";
    }
}