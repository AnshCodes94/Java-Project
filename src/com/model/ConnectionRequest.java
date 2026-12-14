package com.model;

public class ConnectionRequest {
    private int requestId;
    private int requesterId;
    private int receiverId;
    private String status;
    private String createdAt;

    public ConnectionRequest() {
    }

    public ConnectionRequest(int requestId, int requesterId, int receiverId, String status, String createdAt) {
        this.requestId = requestId;
        this.requesterId = requesterId;
        this.receiverId = receiverId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(int requesterId) {
        this.requesterId = requesterId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "{requestId = " + requestId + ", requesterId = " + requesterId
                + ", receiverId = " + receiverId + ", status = " + status
                + ", createdAt = " + createdAt + "}";
    }
}