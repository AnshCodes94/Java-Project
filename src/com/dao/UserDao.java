package com.dao;

import com.config.DatabaseConfig;
import com.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDao extends BaseDao {

    public record AuthRecord(int userId, String passwordHash) {
    }

    public List<User> findAllProfiles(boolean includeEmail) {
        String sql = includeEmail
                ? "SELECT v.user_id, v.name, u.email, v.college, v.bio, v.skill_level, v.availability, "
                  + "v.rating_avg, v.sessions_completed, v.teach_skills, v.learn_skills "
                  + "FROM v_user_profiles v JOIN users u ON u.user_id = v.user_id ORDER BY v.user_id"
                : "SELECT user_id, name, NULL AS email, college, bio, skill_level, availability, "
                  + "rating_avg, sessions_completed, teach_skills, learn_skills "
                  + "FROM v_user_profiles ORDER BY user_id";

        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch users", e);
        }
    }

    public User findProfileById(int userId, boolean includeEmail) {
        String sql = includeEmail
                ? "SELECT v.user_id, v.name, u.email, v.college, v.bio, v.skill_level, v.availability, "
                  + "v.rating_avg, v.sessions_completed, v.teach_skills, v.learn_skills "
                  + "FROM v_user_profiles v JOIN users u ON u.user_id = v.user_id WHERE v.user_id = ?"
                : "SELECT user_id, name, NULL AS email, college, bio, skill_level, availability, "
                  + "rating_avg, sessions_completed, teach_skills, learn_skills "
                  + "FROM v_user_profiles WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch user profile", e);
        }
    }

    public AuthRecord findAuthByEmail(String email) {
        String sql = "SELECT user_id, password_hash FROM users WHERE LOWER(email) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AuthRecord(rs.getInt("user_id"), rs.getString("password_hash"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw mapSqlException("Failed to look up user by email", e);
        }
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw mapSqlException("Failed to check email availability", e);
        }
    }

    public int createUser(String name, String email, String passwordHash, String college) {
        String sql = "INSERT INTO users (name, email, password_hash, college) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, college);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("User creation did not return generated ID.");
        } catch (SQLException e) {
            throw mapSqlException("Failed to create user", e);
        }
    }

    public boolean updateUser(int userId, String name, String bio, String college, String skillLevel, String availability) {
        String sql = "UPDATE users SET name = ?, bio = ?, college = ?, skill_level = ?, availability = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, bio);
            ps.setString(3, college);
            ps.setString(4, skillLevel);
            ps.setString(5, availability);
            ps.setInt(6, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw mapSqlException("Failed to update profile", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("email"),
                getStringOrEmpty(rs, "college"),
                getStringOrEmpty(rs, "bio"),
                rs.getString("skill_level"),
                rs.getString("availability"),
                getNullableDouble(rs, "rating_avg"),
                rs.getInt("sessions_completed"),
                getStringOrEmpty(rs, "teach_skills"),
                getStringOrEmpty(rs, "learn_skills")
        );
    }
}
