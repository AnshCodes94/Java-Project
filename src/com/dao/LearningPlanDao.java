package com.dao;

import com.model.LearningPlan;
import com.model.Milestone;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LearningPlanDao {
    private final Connection connection;

    public LearningPlanDao(Connection connection) {
        this.connection = connection;
    }

    public LearningPlan getPlan(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM learning_plans WHERE user_id = ? ORDER BY plan_id LIMIT 1");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new LearningPlan(
                        rs.getInt("plan_id"), rs.getInt("user_id"),
                        rs.getString("title"), rs.getString("created_at"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    public List<Milestone> getMilestones(int planId) {
        List<Milestone> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM milestones WHERE plan_id = ? ORDER BY step_no");
            ps.setInt(1, planId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Milestone(
                        rs.getInt("milestone_id"), rs.getInt("plan_id"),
                        rs.getString("milestone_text"), rs.getBoolean("is_done"),
                        rs.getInt("step_no")));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public boolean addMilestone(int userId, String text) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_add_milestone(?, ?)}");
            cs.setInt(1, userId);
            cs.setString(2, text);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public boolean toggleMilestone(int userId, int milestoneId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_toggle_milestone(?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, milestoneId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public boolean removeMilestone(int userId, int milestoneId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_remove_milestone(?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, milestoneId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }
}