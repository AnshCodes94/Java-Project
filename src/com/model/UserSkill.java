package com.model;

public class UserSkill {
    private int userSkillId;
    private int userId;
    private int skillId;
    private String skillType;

    public UserSkill() {
    }

    public UserSkill(int userSkillId, int userId, int skillId, String skillType) {
        this.userSkillId = userSkillId;
        this.userId = userId;
        this.skillId = skillId;
        this.skillType = skillType;
    }

    public int getUserSkillId() {
        return userSkillId;
    }

    public void setUserSkillId(int userSkillId) {
        this.userSkillId = userSkillId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillType() {
        return skillType;
    }

    public void setSkillType(String skillType) {
        this.skillType = skillType;
    }

    public String toString() {
        return "{userSkillId = " + userSkillId + ", userId = " + userId
                + ", skillId = " + skillId + ", skillType = " + skillType + "}";
    }
}