package com.service;

import com.dao.LeaderboardDao;
import com.model.LeaderboardEntry;

import java.util.List;
import java.util.Map;

public class LeaderboardService {
    private final LeaderboardDao leaderboardDao;

    public LeaderboardService(LeaderboardDao leaderboardDao) {
        this.leaderboardDao = leaderboardDao;
    }

    public List<Map<String, Object>> getLeaderboard() {
        return leaderboardDao.findLeaderboard().stream()
                .map(LeaderboardEntry::toMap)
                .toList();
    }
}
