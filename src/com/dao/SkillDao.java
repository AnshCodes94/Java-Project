package com.dao;

import com.config.DatabaseConfig;
import com.model.Skill;
import com.model.UserSkill;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SkillDao extends BaseDao {

    public List<Skill> findAllSkills() {
        String sql = "SELECT skill_id, name FROM skills ORDER BY name";
        List<Skill> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Skill(rs.getInt("skill_id"), rs.getString("name")));
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch skills", e);
        }
    }

    public List<UserSkill> findAllUserSkills() {
        String sql = "SELECT us.user_skill_id, us.user_id, us.skill_id, us.skill_type, s.name AS skill_name "
                + "FROM user_skills us JOIN skills s ON s.skill_id = us.skill_id ORDER BY us.user_skill_id";
        List<UserSkill> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUserSkill(rs));
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch user skills", e);
        }
    }

    public List<UserSkill> findUserSkillsByUserId(int userId) {
        String sql = "SELECT us.user_skill_id, us.user_id, us.skill_id, us.skill_type, s.name AS skill_name "
                + "FROM user_skills us JOIN skills s ON s.skill_id = us.skill_id "
                + "WHERE us.user_id = ? ORDER BY us.skill_type, s.name";
        List<UserSkill> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUserSkill(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw mapSqlException("Failed to fetch user skills", e);
        }
    }

    public void addUserSkill(int userId, String skillName, String type) {
        String sql = "{CALL rpc_add_skill(?, ?, ?)}";
        try (Connection conn = DatabaseConfig.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, userId);
            cs.setString(2, skillName);
            cs.setString(3, type);
            cs.execute();
        } catch (SQLException e) {
            throw mapSqlException("Failed to add skill", e);
        }
    }

    public boolean removeUserSkill(int userId, int userSkillId) {
        String sql = "DELETE FROM user_skills WHERE user_skill_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userSkillId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw mapSqlException("Failed to remove skill", e);
        }
    }

    private UserSkill mapUserSkill(ResultSet rs) throws SQLException {
        return new UserSkill(
                rs.getInt("user_skill_id"),
                rs.getInt("user_id"),
                rs.getInt("skill_id"),
                rs.getString("skill_type"),
                rs.getString("skill_name")
        );
    }
}
