package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class LeaderboardEntry {
    private int userId;
    private String name;
    private String college;
    private Double ratingAvg;
    private int sessionsCompleted;
    private int rankNo;

    public LeaderboardEntry() {
    }

    public LeaderboardEntry(int userId, String name, String college, Double ratingAvg, int sessionsCompleted, int rankNo) {
        this.userId = userId;
        this.name = name;
        this.college = college;
        this.ratingAvg = ratingAvg;
        this.sessionsCompleted = sessionsCompleted;
        this.rankNo = rankNo;
    }

    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getCollege() { return college; }
    public Double getRatingAvg() { return ratingAvg; }
    public int getSessionsCompleted() { return sessionsCompleted; }
    public int getRankNo() { return rankNo; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("user_id", userId);
        map.put("name", name);
        map.put("college", college);
        map.put("rating_avg", ratingAvg);
        map.put("sessions_completed", sessionsCompleted);
        map.put("rank_no", rankNo);
        return map;
    }
}
