package com.model;

public class Session {
    private int sessionId;
    private int requestId;
    private int skillId;
    private String scheduledAt;
    private String status;
    private String meetingLink;

    public Session() {
    }

    public Session(int sessionId, int requestId, int skillId, String scheduledAt, String status, String meetingLink) {
        this.sessionId = sessionId;
        this.requestId = requestId;
        this.skillId = skillId;
        this.scheduledAt = scheduledAt;
        this.status = status;
        this.meetingLink = meetingLink;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(String scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMeetingLink() {
        return meetingLink;
    }

    public void setMeetingLink(String meetingLink) {
        this.meetingLink = meetingLink;
    }

    public String toString() {
        return "{sessionId = " + sessionId + ", requestId = " + requestId
                + ", skillId = " + skillId + ", scheduledAt = " + scheduledAt
                + ", status = " + status + ", meetingLink = " + meetingLink + "}";
    }
}