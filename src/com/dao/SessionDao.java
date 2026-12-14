package com.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SessionDao {
    private final Connection connection;

    public SessionDao(Connection connection) {
        this.connection = connection;
    }

    public boolean schedule(int userId, int requestId, int skillId, String when) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_schedule_session(?, ?, ?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, requestId);
            cs.setInt(3, skillId);
            cs.setString(4, when);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public void printForUser(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM v_session_details WHERE requester_id = ? OR receiver_id = ? ORDER BY scheduled_at");
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            System.out.printf("%-5s %-15s %-26s %-26s %-11s %-20s %s%n",
                    "ID", "Skill", "Requester", "Receiver", "Status", "Scheduled At", "Meeting Link");
            while (rs.next()) {
                System.out.printf("%-5d %-15s %-26s %-26s %-11s %-20s %s%n",
                        rs.getInt("session_id"), rs.getString("skill_name"),
                        rs.getString("requester_name") + " (id " + rs.getInt("requester_id") + ")",
                        rs.getString("receiver_name") + " (id " + rs.getInt("receiver_id") + ")",
                        rs.getString("status"), rs.getString("scheduled_at"),
                        rs.getString("meeting_link"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public boolean complete(int userId, int sessionId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_complete_session(?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, sessionId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public boolean cancel(int userId, int sessionId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_cancel_session(?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, sessionId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }
}