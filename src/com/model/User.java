package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class User extends Person {
    private String college;
    private String bio;
    private String skillLevel;
    private String availability;
    private Double ratingAvg;
    private int sessionsCompleted;
    private String teachSkills;
    private String learnSkills;

    public User() {
    }

    public User(int id, String name, String email, String college, String bio,
                String skillLevel, String availability, Double ratingAvg,
                int sessionsCompleted, String teachSkills, String learnSkills) {
        super(id, name, email);
        this.college = college;
        this.bio = bio;
        this.skillLevel = skillLevel;
        this.availability = availability;
        this.ratingAvg = ratingAvg;
        this.sessionsCompleted = sessionsCompleted;
        this.teachSkills = teachSkills;
        this.learnSkills = learnSkills;
    }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getSkillLevel() { return skillLevel; }
    public void setSkillLevel(String skillLevel) { this.skillLevel = skillLevel; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public Double getRatingAvg() { return ratingAvg; }
    public void setRatingAvg(Double ratingAvg) { this.ratingAvg = ratingAvg; }

    public int getSessionsCompleted() { return sessionsCompleted; }
    public void setSessionsCompleted(int sessionsCompleted) { this.sessionsCompleted = sessionsCompleted; }

    public String getTeachSkills() { return teachSkills; }
    public void setTeachSkills(String teachSkills) { this.teachSkills = teachSkills; }

    public String getLearnSkills() { return learnSkills; }
    public void setLearnSkills(String learnSkills) { this.learnSkills = learnSkills; }

    public Map<String, Object> toMap(boolean includeEmail) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("user_id", getId());
        map.put("name", getName());
        if (includeEmail) {
            map.put("email", getEmail());
        }
        map.put("college", college);
        map.put("bio", bio);
        map.put("skill_level", skillLevel);
        map.put("availability", availability);
        map.put("rating_avg", ratingAvg);
        map.put("sessions_completed", sessionsCompleted);
        map.put("teach_skills", teachSkills);
        map.put("learn_skills", learnSkills);
        return map;
    }
}
