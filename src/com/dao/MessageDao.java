package com.dao;

import com.config.DatabaseConfig;
import com.model.Message;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MessageDao extends BaseDao {

    public List<Message> findMessagesBetween(int userId, int partnerId) {
        String sql = "SELECT message_id, sender_id, receiver_id, body, created_at "
                + "FROM messages "
                + "WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?) "
                + "ORDER BY created_at ASC, message_id ASC";
        List<Message> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, partnerId);
            ps.setInt(3, partnerId);
            ps.setInt(4, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapMessage(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch messages", e);
        }
    }

    public void sendMessage(int senderId, int receiverId, String body) {
        String sql = "{CALL rpc_send_message(?, ?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, senderId);
            cs.setInt(2, receiverId);
            cs.setString(3, body);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to send message", e);
        }
    }

    private Message mapMessage(ResultSet rs) throws SQLException {
        return new Message(
                rs.getInt("message_id"),
                rs.getInt("sender_id"),
                rs.getInt("receiver_id"),
                rs.getString("body"),
                getTimestampIso(rs, "created_at")
        );
    }
}
