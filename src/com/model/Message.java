package com.model;

public class Message {
    private int messageId;
    private int senderId;
    private int receiverId;
    private String body;
    private String createdAt;

    public Message() {
    }

    public Message(int messageId, int senderId, int receiverId, String body, String createdAt) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.body = body;
        this.createdAt = createdAt;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "{messageId = " + messageId + ", senderId = " + senderId
                + ", receiverId = " + receiverId + ", body = " + body
                + ", createdAt = " + createdAt + "}";
    }
}