package com.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReviewDao {
    private final Connection connection;

    public ReviewDao(Connection connection) {
        this.connection = connection;
    }

    public boolean submit(int reviewerId, int sessionId, int revieweeId, int rating, String text) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_submit_review(?, ?, ?, ?, ?)}");
            cs.setInt(1, reviewerId);
            cs.setInt(2, sessionId);
            cs.setInt(3, revieweeId);
            cs.setInt(4, rating);
            cs.setString(5, text);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public void printReceived(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT rv.review_id, rv.session_id, u.name AS reviewer_name, rv.rating, rv.review_text, rv.created_at "
                    + "FROM reviews rv JOIN users u ON u.user_id = rv.reviewer_id "
                    + "WHERE rv.reviewee_id = ? ORDER BY rv.review_id");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            System.out.printf("%-5s %-8s %-20s %-7s %-12s %s%n",
                    "ID", "Session", "Reviewer", "Rating", "Date", "Review");
            while (rs.next()) {
                System.out.printf("%-5d %-8d %-20s %-7d %-12s %s%n",
                        rs.getInt("review_id"), rs.getInt("session_id"),
                        rs.getString("reviewer_name"), rs.getInt("rating"),
                        rs.getString("created_at"), rs.getString("review_text"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}