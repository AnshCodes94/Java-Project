package com.dao;

import com.config.DatabaseConfig;
import com.model.Session;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SessionDao extends BaseDao {

    public List<Session> findSessionsForUser(int userId) {
        String sql = "SELECT session_id, request_id, skill_id, skill_name, "
                + "requester_id, requester_name, receiver_id, receiver_name, "
                + "scheduled_at, status, meeting_link "
                + "FROM v_session_details WHERE requester_id = ? OR receiver_id = ? ORDER BY scheduled_at";
        List<Session> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSession(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch sessions", e);
        }
    }

    public Session findById(int sessionId) {
        String sql = "SELECT session_id, request_id, skill_id, skill_name, "
                + "requester_id, requester_name, receiver_id, receiver_name, "
                + "scheduled_at, status, meeting_link "
                + "FROM v_session_details WHERE session_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSession(rs) : null;
            }
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch session", e);
        }
    }

    public void scheduleSession(int userId, int requestId, int skillId, String scheduledAt) {
        String sql = "{CALL rpc_schedule_session(?, ?, ?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setInt(2, requestId);
            cs.setInt(3, skillId);
            cs.setString(4, scheduledAt);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to schedule session", e);
        }
    }

    public void completeSession(int userId, int sessionId) {
        String sql = "{CALL rpc_complete_session(?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setInt(2, sessionId);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to complete session", e);
        }
    }

    public void cancelSession(int userId, int sessionId) {
        String sql = "{CALL rpc_cancel_session(?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setInt(2, sessionId);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to cancel session", e);
        }
    }

    public int cancelMissedSessions() {
        String sql = "{CALL sp_cancel_missed_sessions(?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.execute();
            return cs.getInt(1);
        } catch (SQLException e) {
            throw mapSqlException("Failed to cancel missed sessions", e);
        }
    }

    private Session mapSession(ResultSet rs) throws SQLException {
        return new Session(
                rs.getInt("session_id"),
                rs.getInt("request_id"),
                rs.getInt("skill_id"),
                rs.getString("skill_name"),
                rs.getInt("requester_id"),
                rs.getString("requester_name"),
                rs.getInt("receiver_id"),
                rs.getString("receiver_name"),
                getStringOrEmpty(rs, "scheduled_at"),
                rs.getString("status"),
                getStringOrEmpty(rs, "meeting_link")
        );
    }
}
