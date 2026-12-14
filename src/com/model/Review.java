package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Review implements Identifiable {
    private int id;
    private int sessionId;
    private int reviewerId;
    private int revieweeId;
    private int rating;
    private String reviewText;
    private String createdAt;

    public Review() {
    }

    public Review(int id, int sessionId, int reviewerId, int revieweeId,
                  int rating, String reviewText, String createdAt) {
        this.id = id;
        this.sessionId = sessionId;
        this.reviewerId = reviewerId;
        this.revieweeId = revieweeId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.createdAt = createdAt;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getReviewerId() { return reviewerId; }
    public void setReviewerId(int reviewerId) { this.reviewerId = reviewerId; }

    public int getRevieweeId() { return revieweeId; }
    public void setRevieweeId(int revieweeId) { this.revieweeId = revieweeId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("review_id", id);
        map.put("session_id", sessionId);
        map.put("reviewer_id", reviewerId);
        map.put("reviewee_id", revieweeId);
        map.put("rating", rating);
        map.put("review_text", reviewText);
        map.put("created_at", createdAt);
        return map;
    }
}
