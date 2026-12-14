package com.service;

import com.dao.LearningPlanDao;
import com.dao.RequestDao;
import com.dao.ReviewDao;
import com.dao.SessionDao;
import com.dao.SkillDao;
import com.dao.UserDao;
import com.model.ConnectionRequest;
import com.model.LearningPlan;
import com.model.Milestone;
import com.model.Review;
import com.model.Session;
import com.model.Skill;
import com.model.User;
import com.model.UserSkill;
import com.util.NotFoundException;
import com.util.ValidationException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class UserService {
    private static final Set<String> VALID_LEVELS = Set.of("Beginner", "Intermediate", "Advanced");
    private static final Set<String> VALID_AVAILABILITY = Set.of("Flexible", "Weekday evenings", "Weekends");

    private final UserDao userDao;
    private final SkillDao skillDao;
    private final RequestDao requestDao;
    private final SessionDao sessionDao;
    private final ReviewDao reviewDao;
    private final LearningPlanDao planDao;

    public UserService(UserDao userDao, SkillDao skillDao, RequestDao requestDao,
                       SessionDao sessionDao, ReviewDao reviewDao, LearningPlanDao planDao) {
        this.userDao = userDao;
        this.skillDao = skillDao;
        this.requestDao = requestDao;
        this.sessionDao = sessionDao;
        this.reviewDao = reviewDao;
        this.planDao = planDao;
    }

    public Map<String, Object> getDatabaseSnapshot(Integer currentUserId) {
        boolean loggedIn = currentUserId != null;

        List<Map<String, Object>> users = userDao.findAllProfiles(loggedIn).stream()
                .map(u -> u.toMap(loggedIn && u.getId() == currentUserId))
                .toList();

        List<Map<String, Object>> skills = skillDao.findAllSkills().stream()
                .map(Skill::toMap)
                .toList();

        List<Map<String, Object>> userSkills = skillDao.findAllUserSkills().stream()
                .map(UserSkill::toMap)
                .toList();

        List<Map<String, Object>> requests = loggedIn
                ? requestDao.findRequestsForUser(currentUserId).stream().map(ConnectionRequest::toMap).toList()
                : Collections.emptyList();

        List<Map<String, Object>> sessions = loggedIn
                ? sessionDao.findSessionsForUser(currentUserId).stream().map(Session::toMap).toList()
                : Collections.emptyList();

        List<Map<String, Object>> reviews = reviewDao.findAllReviews().stream()
                .map(Review::toMap)
                .toList();

        List<Map<String, Object>> plans = loggedIn
                ? planDao.findPlansForUser(currentUserId).stream().map(LearningPlan::toMap).toList()
                : Collections.emptyList();

        List<Map<String, Object>> milestones = loggedIn
                ? planDao.findMilestonesForUser(currentUserId).stream().map(Milestone::toMap).toList()
                : Collections.emptyList();

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("users", users);
        snapshot.put("skills", skills);
        snapshot.put("user_skills", userSkills);
        snapshot.put("connection_requests", requests);
        snapshot.put("learning_sessions", sessions);
        snapshot.put("session_reviews", reviews);
        snapshot.put("learning_plans", plans);
        snapshot.put("learning_plan_milestones", milestones);
        return snapshot;
    }

    public List<Map<String, Object>> getPublicProfiles() {
        return userDao.findAllProfiles(false).stream()
                .map(u -> u.toMap(false))
                .toList();
    }

    public Map<String, Object> getUserProfile(int userId, boolean includeEmail) {
        User user = userDao.findProfileById(userId, includeEmail);
        if (user == null) {
            throw new NotFoundException("User not found.");
        }
        Map<String, Object> data = user.toMap(includeEmail);
        data.put("skills", skillDao.findUserSkillsByUserId(userId).stream().map(UserSkill::toMap).toList());
        data.put("reviews", reviewDao.findByReviewee(userId).stream().map(Review::toMap).toList());
        return data;
    }

    public Map<String, Object> updateProfile(int userId, String name, String bio,
                                             String college, String level, String availability) {
        String cleanName = name == null ? "" : name.trim();
        String cleanBio = bio == null ? "" : bio.trim();
        String cleanCollege = college == null ? "" : college.trim();
        String cleanLevel = (level == null || level.isBlank()) ? "Beginner" : level.trim();
        String cleanAvail = (availability == null || availability.isBlank()) ? "Flexible" : availability.trim();

        if (cleanName.isEmpty()) {
            throw new ValidationException("Name is required.");
        }
        if (!VALID_LEVELS.contains(cleanLevel)) {
            throw new ValidationException("Skill level must be Beginner, Intermediate, or Advanced.");
        }
        if (!VALID_AVAILABILITY.contains(cleanAvail)) {
            throw new ValidationException("Availability must be Flexible, Weekday evenings, or Weekends.");
        }

        boolean updated = userDao.updateUser(userId, cleanName, cleanBio, cleanCollege, cleanLevel, cleanAvail);
        if (!updated) {
            throw new NotFoundException("User not found.");
        }
        return getUserProfile(userId, true);
    }
}
