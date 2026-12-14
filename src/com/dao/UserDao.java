package com.dao;

import com.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDao {
    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = connection;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("college"),
                rs.getString("bio"),
                rs.getString("skill_level"),
                rs.getString("availability"));
    }

    public User getByEmail(String email) {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    public User getById(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    public User add(User user) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO users (name, email, college, bio, skill_level, availability) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getCollege());
            ps.setString(4, user.getBio());
            ps.setString(5, user.getSkillLevel());
            ps.setString(6, user.getAvailability());
            int rows = ps.executeUpdate();
            if (rows == 1) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                }
                return user;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    public boolean update(User user) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "UPDATE users SET name = ?, college = ?, bio = ?, skill_level = ?, availability = ? WHERE user_id = ?");
            ps.setString(1, user.getName());
            ps.setString(2, user.getCollege());
            ps.setString(3, user.getBio());
            ps.setString(4, user.getSkillLevel());
            ps.setString(5, user.getAvailability());
            ps.setInt(6, user.getUserId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public void printProfile(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM v_user_profiles WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("\n----- My Profile -----");
                System.out.println("Name         : " + rs.getString("name"));
                System.out.println("College      : " + rs.getString("college"));
                System.out.println("Bio          : " + rs.getString("bio"));
                System.out.println("Skill Level  : " + rs.getString("skill_level"));
                System.out.println("Availability : " + rs.getString("availability"));
                String rating = rs.getString("rating_avg");
                if (rating == null) {
                    rating = "No ratings yet";
                }
                System.out.println("Avg Rating   : " + rating);
                System.out.println("Sessions Done: " + rs.getInt("sessions_completed"));
                System.out.println("Can Teach    : " + rs.getString("teach_skills"));
                System.out.println("Wants to Learn: " + rs.getString("learn_skills"));
            } else {
                System.out.println("Profile not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void printAllUsers() {
        try {
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT user_id, name, college, skill_level, rating_avg, teach_skills, learn_skills FROM v_user_profiles ORDER BY user_id");
            System.out.printf("%-5s %-20s %-22s %-13s %-7s %-25s %s%n",
                    "ID", "Name", "College", "Level", "Rating", "Teaches", "Wants to learn");
            while (rs.next()) {
                String rating = rs.getString("rating_avg");
                if (rating == null) {
                    rating = "-";
                }
                System.out.printf("%-5d %-20s %-22s %-13s %-7s %-25s %s%n",
                        rs.getInt("user_id"), rs.getString("name"), rs.getString("college"),
                        rs.getString("skill_level"), rating,
                        rs.getString("teach_skills"), rs.getString("learn_skills"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void printLeaderboard() {
        try {
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM v_leaderboard ORDER BY rank_no");
            System.out.printf("%-6s %-20s %-22s %-8s %s%n", "Rank", "Name", "College", "Rating", "Sessions Completed");
            while (rs.next()) {
                System.out.printf("%-6d %-20s %-22s %-8s %d%n",
                        rs.getInt("rank_no"), rs.getString("name"), rs.getString("college"),
                        rs.getString("rating_avg"), rs.getInt("sessions_completed"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}