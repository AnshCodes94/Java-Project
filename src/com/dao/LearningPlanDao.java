package com.dao;

import com.config.DatabaseConfig;
import com.model.LearningPlan;
import com.model.Milestone;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LearningPlanDao extends BaseDao {

    public List<LearningPlan> findPlansForUser(int userId) {
        String sql = "SELECT plan_id, user_id, title, created_at FROM learning_plans WHERE user_id = ? ORDER BY plan_id";
        List<LearningPlan> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPlan(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch learning plans", e);
        }
    }

    public List<Milestone> findMilestonesForUser(int userId) {
        String sql = "SELECT m.milestone_id, m.plan_id, m.milestone_text, m.is_done, m.step_no "
                + "FROM milestones m JOIN learning_plans p ON p.plan_id = m.plan_id "
                + "WHERE p.user_id = ? ORDER BY m.plan_id, m.step_no";
        List<Milestone> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapMilestone(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch milestones", e);
        }
    }

    public int createPlan(int userId, String title) {
        String sql = "INSERT INTO learning_plans (user_id, title) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("Failed to create learning plan.");
        } catch (SQLException e) {
            throw mapSqlException("Failed to create learning plan", e);
        }
    }

    public void addMilestone(int userId, String text) {
        String sql = "{CALL rpc_add_milestone(?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setString(2, text);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to add milestone", e);
        }
    }

    public boolean toggleMilestone(int userId, int milestoneId) {
        String sql = "UPDATE milestones m JOIN learning_plans p ON p.plan_id = m.plan_id "
                + "SET m.is_done = NOT m.is_done WHERE m.milestone_id = ? AND p.user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, milestoneId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw mapSqlException("Failed to toggle milestone", e);
        }
    }

    public boolean removeMilestone(int userId, int milestoneId) {
        String sql = "DELETE m FROM milestones m JOIN learning_plans p ON p.plan_id = m.plan_id "
                + "WHERE m.milestone_id = ? AND p.user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, milestoneId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw mapSqlException("Failed to remove milestone", e);
        }
    }

    private LearningPlan mapPlan(ResultSet rs) throws SQLException {
        return new LearningPlan(
                rs.getInt("plan_id"),
                rs.getInt("user_id"),
                rs.getString("title"),
                getStringOrEmpty(rs, "created_at")
        );
    }

    private Milestone mapMilestone(ResultSet rs) throws SQLException {
        return new Milestone(
                rs.getInt("milestone_id"),
                rs.getInt("plan_id"),
                rs.getString("milestone_text"),
                rs.getBoolean("is_done"),
                rs.getInt("step_no")
        );
    }
}
