package com.dao;

import com.config.DatabaseConfig;
import com.model.ConnectionRequest;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RequestDao extends BaseDao {

    public List<ConnectionRequest> findRequestsForUser(int userId) {
        String sql = "SELECT request_id, requester_id, receiver_id, status, created_at "
                + "FROM requests WHERE requester_id = ? OR receiver_id = ? ORDER BY request_id";
        List<ConnectionRequest> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRequest(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch connection requests", e);
        }
    }

    public ConnectionRequest findById(int requestId) {
        String sql = "SELECT request_id, requester_id, receiver_id, status, created_at "
                + "FROM requests WHERE request_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRequest(rs) : null;
            }
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch request", e);
        }
    }

    public void sendRequest(int requesterId, int receiverId) {
        String sql = "{CALL rpc_send_request(?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, requesterId);
            cs.setInt(2, receiverId);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to send connection request", e);
        }
    }

    public void respondRequest(int userId, int requestId, boolean accept) {
        String sql = "{CALL rpc_respond_request(?, ?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setInt(2, requestId);
            cs.setBoolean(3, accept);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to respond to request", e);
        }
    }

    public void cancelRequest(int userId, int requestId) {
        String sql = "{CALL rpc_cancel_request(?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setInt(2, requestId);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to cancel request", e);
        }
    }

    private ConnectionRequest mapRequest(ResultSet rs) throws SQLException {
        return new ConnectionRequest(
                rs.getInt("request_id"),
                rs.getInt("requester_id"),
                rs.getInt("receiver_id"),
                rs.getString("status"),
                getStringOrEmpty(rs, "created_at")
        );
    }
}
