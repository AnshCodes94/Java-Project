package com.model;

public class User {
    private int userId;
    private String name;
    private String email;
    private String passwordHash;
    private String college;
    private String bio;
    private String skillLevel;
    private String availability;

    public User() {}

    public User(int userId, String name, String email, String passwordHash,
                String college, String bio, String skillLevel, String availability) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.college = college;
        this.bio = bio;
        this.skillLevel = skillLevel;
        this.availability = availability;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getSkillLevel() { return skillLevel; }
    public void setSkillLevel(String skillLevel) { this.skillLevel = skillLevel; }
    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public String toString() {
        return "{userId = " + userId + ", name = " + name + ", email = " + email
                + ", college = " + college + ", skillLevel = " + skillLevel
                + ", availability = " + availability + "}";
    }
}