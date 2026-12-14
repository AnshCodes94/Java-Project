package com.dao;

import com.config.DatabaseConfig;
import com.model.Notification;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao extends BaseDao {

    public List<Notification> findNotifications(int userId, boolean unreadOnly) {
        String sql = unreadOnly
                ? "SELECT notification_id, user_id, message, link, is_read, created_at "
                  + "FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY created_at DESC LIMIT 15"
                : "SELECT notification_id, user_id, message, link, is_read, created_at "
                  + "FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT 15";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapNotification(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch notifications", e);
        }
    }

    public void markAllRead(int userId) {
        String sql = "{CALL rpc_mark_notifications_read(?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to mark notifications read", e);
        }
    }

    private Notification mapNotification(ResultSet rs) throws SQLException {
        return new Notification(
                rs.getInt("notification_id"),
                rs.getInt("user_id"),
                rs.getString("message"),
                rs.getString("link"),
                rs.getBoolean("is_read"),
                getTimestampIso(rs, "created_at")
        );
    }
}
