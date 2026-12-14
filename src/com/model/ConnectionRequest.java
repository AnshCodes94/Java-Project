package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class ConnectionRequest implements Identifiable {
    private int id;
    private int requesterId;
    private int receiverId;
    private String status;
    private String createdAt;

    public ConnectionRequest() {
    }

    public ConnectionRequest(int id, int requesterId, int receiverId, String status, String createdAt) {
        this.id = id;
        this.requesterId = requesterId;
        this.receiverId = receiverId;
        this.status = status;
        this.createdAt = createdAt;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("request_id", id);
        map.put("requester_id", requesterId);
        map.put("receiver_id", receiverId);
        map.put("status", status);
        map.put("created_at", createdAt);
        return map;
    }
}
