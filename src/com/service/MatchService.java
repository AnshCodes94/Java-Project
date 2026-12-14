package com.service;

import com.dao.SkillDao;
import com.dao.UserDao;
import com.model.User;
import com.model.UserSkill;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class MatchService {
    private final UserDao userDao;
    private final SkillDao skillDao;

    public MatchService(UserDao userDao, SkillDao skillDao) {
        this.userDao = userDao;
        this.skillDao = skillDao;
    }

    public List<Map<String, Object>> findMatches(int currentUserId, String skillFilter,
                                                 String collegeFilter, String levelFilter,
                                                 String availabilityFilter, boolean mutualOnly) {
        List<User> allUsers = userDao.findAllProfiles(false);
        List<UserSkill> allSkills = skillDao.findAllUserSkills();

        Map<Integer, List<UserSkill>> skillsByUser = allSkills.stream()
                .collect(Collectors.groupingBy(UserSkill::getUserId));

        List<UserSkill> mySkills = skillsByUser.getOrDefault(currentUserId, List.of());

        return allUsers.stream()
                .filter(u -> u.getId() != currentUserId)
                .filter(u -> matchesText(u.getCollege(), collegeFilter))
                .filter(u -> matchesExact(u.getSkillLevel(), levelFilter))
                .filter(u -> matchesExact(u.getAvailability(), availabilityFilter))
                .map(other -> buildMatchRow(other, mySkills, skillsByUser.getOrDefault(other.getId(), List.of())))
                .filter(row -> matchesSkillFilter(row, skillFilter))
                .filter(row -> !mutualOnly || Boolean.TRUE.equals(row.get("perfect")))
                .sorted(Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("score")).reversed())
                .toList();
    }

    public static Map<String, Object> computeMatch(List<UserSkill> mySkills, List<UserSkill> theirSkills) {
        Set<Integer> myLearnIds = mySkills.stream()
                .filter(s -> "learn".equals(s.getSkillType()))
                .map(UserSkill::getSkillId)
                .collect(Collectors.toSet());

        Set<Integer> myTeachIds = mySkills.stream()
                .filter(s -> "teach".equals(s.getSkillType()))
                .map(UserSkill::getSkillId)
                .collect(Collectors.toSet());

        List<String> iLearnFromThem = theirSkills.stream()
                .filter(s -> "teach".equals(s.getSkillType()) && myLearnIds.contains(s.getSkillId()))
                .map(UserSkill::getSkillName)
                .distinct()
                .toList();

        List<String> iTeachThem = theirSkills.stream()
                .filter(s -> "learn".equals(s.getSkillType()) && myTeachIds.contains(s.getSkillId()))
                .map(UserSkill::getSkillName)
                .distinct()
                .toList();

        int denom = Math.max(myLearnIds.size() + myTeachIds.size(), 1);
        int overlap = iLearnFromThem.size() + iTeachThem.size();
        boolean perfect = !iLearnFromThem.isEmpty() && !iTeachThem.isEmpty();
        int bonus = perfect ? 15 : 0;
        int raw = (int) Math.round(((double) overlap / denom) * 85.0) + bonus;
        int floor = overlap > 0 ? 52 : 18;
        int score = Math.min(99, Math.max(floor, raw));

        Set<String> mutual = new LinkedHashSet<>();
        mutual.addAll(iLearnFromThem);
        mutual.addAll(iTeachThem);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("score", score);
        result.put("iLearnFromThem", iLearnFromThem);
        result.put("iTeachThem", iTeachThem);
        result.put("mutual", List.copyOf(mutual));
        result.put("perfect", perfect);
        return result;
    }

    private Map<String, Object> buildMatchRow(User other, List<UserSkill> mySkills, List<UserSkill> theirSkills) {
        Map<String, Object> match = computeMatch(mySkills, theirSkills);
        Map<String, Object> row = other.toMap(false);
        row.putAll(match);
        return row;
    }

    private boolean matchesText(String actual, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return actual != null && actual.toLowerCase().contains(filter.trim().toLowerCase());
    }

    private boolean matchesExact(String actual, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return actual != null && actual.equalsIgnoreCase(filter.trim());
    }

    private boolean matchesSkillFilter(Map<String, Object> row, String skillFilter) {
        if (skillFilter == null || skillFilter.isBlank()) {
            return true;
        }
        String needle = skillFilter.trim().toLowerCase();
        String teach = String.valueOf(row.getOrDefault("teach_skills", "")).toLowerCase();
        String learn = String.valueOf(row.getOrDefault("learn_skills", "")).toLowerCase();
        return teach.contains(needle) || learn.contains(needle);
    }
}
