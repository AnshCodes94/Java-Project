package com.dao;

import com.config.DatabaseConfig;
import com.model.LeaderboardEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardDao extends BaseDao {

    public List<LeaderboardEntry> findLeaderboard() {
        String sql = "SELECT user_id, name, college, rating_avg, sessions_completed, rank_no "
                + "FROM v_leaderboard ORDER BY rank_no ASC, name ASC";
        List<LeaderboardEntry> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new LeaderboardEntry(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        getStringOrEmpty(rs, "college"),
                        getNullableDouble(rs, "rating_avg"),
                        rs.getInt("sessions_completed"),
                        rs.getInt("rank_no")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch leaderboard", e);
        }
    }
}
