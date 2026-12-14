package com.dao;

import com.config.DatabaseConfig;
import com.model.Review;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDao extends BaseDao {

    public List<Review> findAllReviews() {
        String sql = "SELECT review_id, session_id, reviewer_id, reviewee_id, rating, review_text, created_at "
                + "FROM reviews ORDER BY review_id";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapReview(rs));
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch reviews", e);
        }
    }

    public List<Review> findByReviewee(int userId) {
        String sql = "SELECT review_id, session_id, reviewer_id, reviewee_id, rating, review_text, created_at "
                + "FROM reviews WHERE reviewee_id = ? ORDER BY review_id DESC";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapReview(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch user reviews", e);
        }
    }

    public List<Review> findBySession(int sessionId) {
        String sql = "SELECT review_id, session_id, reviewer_id, reviewee_id, rating, review_text, created_at "
                + "FROM reviews WHERE session_id = ? ORDER BY review_id";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapReview(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch session reviews", e);
        }
    }

    public void submitReview(int reviewerId, int sessionId, int revieweeId, int rating, String text) {
        String sql = "{CALL rpc_submit_review(?, ?, ?, ?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, reviewerId);
            cs.setInt(2, sessionId);
            cs.setInt(3, revieweeId);
            cs.setInt(4, rating);
            cs.setString(5, text);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to submit review", e);
        }
    }

    private Review mapReview(ResultSet rs) throws SQLException {
        return new Review(
                rs.getInt("review_id"),
                rs.getInt("session_id"),
                rs.getInt("reviewer_id"),
                rs.getInt("reviewee_id"),
                rs.getInt("rating"),
                getStringOrEmpty(rs, "review_text"),
                getStringOrEmpty(rs, "created_at")
        );
    }
}
