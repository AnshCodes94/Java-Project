package com.dao;

import com.model.ConnectionRequest;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RequestDao {
    private final Connection connection;

    public RequestDao(Connection connection) {
        this.connection = connection;
    }

    public boolean send(int requesterId, int receiverId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_send_request(?, ?)}");
            cs.setInt(1, requesterId);
            cs.setInt(2, receiverId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public List<ConnectionRequest> getForUser(int userId) {
        List<ConnectionRequest> list = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT r.*, a.name AS requester_name, b.name AS receiver_name "
                    + "FROM requests r "
                    + "JOIN users a ON a.user_id = r.requester_id "
                    + "JOIN users b ON b.user_id = r.receiver_id "
                    + "WHERE r.requester_id = ? OR r.receiver_id = ? ORDER BY r.request_id");
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ConnectionRequest(
                        rs.getInt("request_id"),
                        rs.getInt("requester_id"),
                        rs.getInt("receiver_id"),
                        rs.getString("requester_name"),
                        rs.getString("receiver_name"),
                        rs.getString("status"),
                        rs.getString("created_at")));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public boolean respond(int userId, int requestId, boolean accept) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_respond_request(?, ?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, requestId);
            cs.setBoolean(3, accept);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public boolean cancel(int userId, int requestId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_cancel_request(?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, requestId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }
}