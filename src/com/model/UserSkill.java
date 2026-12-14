package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class UserSkill implements Identifiable {
    private int id;
    private int userId;
    private int skillId;
    private String skillType;
    private String skillName;

    public UserSkill() {
    }

    public UserSkill(int id, int userId, int skillId, String skillType, String skillName) {
        this.id = id;
        this.userId = userId;
        this.skillId = skillId;
        this.skillType = skillType;
        this.skillName = skillName;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getSkillId() { return skillId; }
    public void setSkillId(int skillId) { this.skillId = skillId; }

    public String getSkillType() { return skillType; }
    public void setSkillType(String skillType) { this.skillType = skillType; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("user_skill_id", id);
        map.put("user_id", userId);
        map.put("skill_id", skillId);
        map.put("skill_type", skillType);
        if (skillName != null) {
            map.put("skill_name", skillName);
        }
        return map;
    }
}
