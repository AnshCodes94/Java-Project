package com.model;

public class Review {
    private int reviewId;
    private int sessionId;
    private int reviewerId;
    private int revieweeId;
    private int rating;
    private String reviewText;
    private String createdAt;

    public Review() {
    }

    public Review(int reviewId, int sessionId, int reviewerId, int revieweeId,
            int rating, String reviewText, String createdAt) {
        this.reviewId = reviewId;
        this.sessionId = sessionId;
        this.reviewerId = reviewerId;
        this.revieweeId = revieweeId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.createdAt = createdAt;
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }

    public int getRevieweeId() {
        return revieweeId;
    }

    public void setRevieweeId(int revieweeId) {
        this.revieweeId = revieweeId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String toString() {
        return "{reviewId = " + reviewId + ", sessionId = " + sessionId
                + ", reviewerId = " + reviewerId + ", revieweeId = " + revieweeId
                + ", rating = " + rating + ", reviewText = " + reviewText + "}";
    }
}