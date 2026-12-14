package com.dao;

import com.model.Message;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {
    private final Connection connection;

    public MessageDao(Connection connection) {
        this.connection = connection;
    }

    public boolean send(int senderId, int receiverId, String body) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_send_message(?, ?, ?)}");
            cs.setInt(1, senderId);
            cs.setInt(2, receiverId);
            cs.setString(3, body);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public List<Message> getConversation(int userId, int otherId) {
        List<Message> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM messages WHERE (sender_id = ? AND receiver_id = ?) "
                    + "OR (sender_id = ? AND receiver_id = ?) ORDER BY created_at, message_id");
            ps.setInt(1, userId);
            ps.setInt(2, otherId);
            ps.setInt(3, otherId);
            ps.setInt(4, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Message(
                        rs.getInt("message_id"), rs.getInt("sender_id"),
                        rs.getInt("receiver_id"), rs.getString("body"),
                        rs.getString("created_at")));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }
}