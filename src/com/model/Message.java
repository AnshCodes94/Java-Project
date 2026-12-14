package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Message implements Identifiable {
    private int id;
    private int senderId;
    private int receiverId;
    private String body;
    private String createdAt;

    public Message() {
    }

    public Message(int id, int senderId, int receiverId, String body, String createdAt) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.body = body;
        this.createdAt = createdAt;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("message_id", id);
        map.put("sender_id", senderId);
        map.put("receiver_id", receiverId);
        map.put("body", body);
        map.put("created_at", createdAt);
        return map;
    }
}
