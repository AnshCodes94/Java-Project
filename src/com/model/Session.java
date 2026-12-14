package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Session implements Identifiable {
    private int id;
    private int requestId;
    private int skillId;
    private String skillName;
    private int requesterId;
    private String requesterName;
    private int receiverId;
    private String receiverName;
    private String scheduledAt;
    private String status;
    private String meetingLink;

    public Session() {
    }

    public Session(int id, int requestId, int skillId, String skillName,
                   int requesterId, String requesterName, int receiverId, String receiverName,
                   String scheduledAt, String status, String meetingLink) {
        this.id = id;
        this.requestId = requestId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.requesterId = requesterId;
        this.requesterName = requesterName;
        this.receiverId = receiverId;
        this.receiverName = receiverName;
        this.scheduledAt = scheduledAt;
        this.status = status;
        this.meetingLink = meetingLink;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public int getReceiverId() { return receiverId; }
    public void setReceiverId(int receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(String scheduledAt) { this.scheduledAt = scheduledAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("session_id", id);
        map.put("request_id", requestId);
        map.put("skill_id", skillId);
        map.put("skill_name", skillName);
        map.put("requester_id", requesterId);
        map.put("requester_name", requesterName);
        map.put("receiver_id", receiverId);
        map.put("receiver_name", receiverName);
        map.put("scheduled_at", scheduledAt);
        map.put("status", status);
        map.put("meeting_link", meetingLink);
        return map;
    }
}
