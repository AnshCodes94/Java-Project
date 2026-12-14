package com.service;

import com.dao.ReviewDao;
import com.model.Review;
import com.util.ValidationException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReviewService {
    private final ReviewDao reviewDao;

    public ReviewService(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    public Map<String, Object> getUserReviews(int userId) {
        List<Review> reviews = reviewDao.findByReviewee(userId);
        double avg = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("average_rating", Math.round(avg * 10.0) / 10.0);
        result.put("count", reviews.size());
        result.put("reviews", reviews.stream().map(Review::toMap).toList());
        return result;
    }

    public List<Map<String, Object>> getSessionReviews(int sessionId) {
        return reviewDao.findBySession(sessionId).stream()
                .map(Review::toMap)
                .toList();
    }

    public void submitReview(int reviewerId, int sessionId, int revieweeId, int rating, String text) {
        if (sessionId <= 0 || revieweeId <= 0) {
            throw new ValidationException("Valid session_id and reviewee_id are required.");
        }
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5.");
        }
        String cleanText = text == null ? "" : text.trim();
        reviewDao.submitReview(reviewerId, sessionId, revieweeId, rating, cleanText);
    }
}
