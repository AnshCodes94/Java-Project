package com.dao;

import com.model.Notification;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {
    private final Connection connection;

    public NotificationDao(Connection connection) {
        this.connection = connection;
    }

    public List<Notification> getForUser(int userId) {
        List<Notification> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM notifications WHERE user_id = ? ORDER BY notification_id DESC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Notification(
                        rs.getInt("notification_id"), rs.getInt("user_id"),
                        rs.getString("message"), rs.getString("link"),
                        rs.getBoolean("is_read"), rs.getString("created_at")));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public boolean markAllRead(int userId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_mark_notifications_read(?)}");
            cs.setInt(1, userId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }
}