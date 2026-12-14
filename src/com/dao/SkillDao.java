package com.dao;

import com.model.Skill;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SkillDao {
    private final Connection connection;

    public SkillDao(Connection connection) {
        this.connection = connection;
    }

    public List<Skill> getAll() {
        List<Skill> list = new ArrayList<>();
        try {
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM skills ORDER BY name");
            while (rs.next()) {
                list.add(new Skill(rs.getInt("skill_id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public void printUserSkills(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT us.user_skill_id, sk.name, us.skill_type FROM user_skills us "
                    + "JOIN skills sk ON sk.skill_id = us.skill_id WHERE us.user_id = ? "
                    + "ORDER BY us.skill_type, sk.name");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            System.out.printf("%-12s %-25s %s%n", "UserSkillID", "Skill", "Type");
            while (rs.next()) {
                System.out.printf("%-12d %-25s %s%n",
                        rs.getInt("user_skill_id"), rs.getString("name"), rs.getString("skill_type"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public boolean addSkill(int userId, String skillName, String type) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_add_skill(?, ?, ?)}");
            cs.setInt(1, userId);
            cs.setString(2, skillName);
            cs.setString(3, type);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public boolean removeSkill(int userId, int userSkillId) {
        try {
            CallableStatement cs = connection.prepareCall("{call rpc_remove_skill(?, ?)}");
            cs.setInt(1, userId);
            cs.setInt(2, userSkillId);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    public void printMatches(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT m.skill_name, l.name AS learner_name, t.name AS teacher_name "
                    + "FROM v_skill_matches m "
                    + "JOIN users l ON l.user_id = m.learner_id "
                    + "JOIN users t ON t.user_id = m.teacher_id "
                    + "WHERE m.learner_id = ? OR m.teacher_id = ?");
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n----- Skill Matches -----");
            System.out.printf("%-20s %-20s %s%n", "Skill", "Learner", "Teacher");
            while (rs.next()) {
                System.out.printf("%-20s %-20s %s%n",
                        rs.getString("skill_name"), rs.getString("learner_name"), rs.getString("teacher_name"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void printMutualMatches(int userId) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT u.name FROM v_mutual_matches m JOIN users u ON u.user_id = m.user_b WHERE m.user_a = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n----- Mutual Matches (you teach each other) -----");
            while (rs.next()) {
                System.out.println(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}