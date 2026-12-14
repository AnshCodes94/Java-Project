package com.service;

import com.dao.LearningPlanDao;
import com.model.LearningPlan;
import com.model.Milestone;
import com.util.NotFoundException;
import com.util.ValidationException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LearningPlanService {
    private final LearningPlanDao planDao;

    public LearningPlanService(LearningPlanDao planDao) {
        this.planDao = planDao;
    }

    public Map<String, Object> getPlansWithProgress(int userId) {
        List<LearningPlan> plans = planDao.findPlansForUser(userId);
        List<Milestone> milestones = planDao.findMilestonesForUser(userId);

        long doneCount = milestones.stream().filter(Milestone::isDone).count();
        int progress = milestones.isEmpty()
                ? 0
                : (int) Math.round((doneCount * 100.0) / milestones.size());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("plans", plans.stream().map(LearningPlan::toMap).toList());
        result.put("milestones", milestones.stream().map(Milestone::toMap).toList());
        result.put("completed_count", doneCount);
        result.put("total_count", milestones.size());
        result.put("progress_percent", progress);
        return result;
    }

    public int createPlan(int userId, String title) {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isEmpty()) {
            throw new ValidationException("Plan title is required.");
        }
        return planDao.createPlan(userId, cleanTitle);
    }

    public void addMilestone(int userId, String text) {
        String cleanText = text == null ? "" : text.trim();
        if (cleanText.isEmpty()) {
            throw new ValidationException("Milestone text is required.");
        }
        planDao.addMilestone(userId, cleanText);
    }

    public void toggleMilestone(int userId, int milestoneId) {
        if (!planDao.toggleMilestone(userId, milestoneId)) {
            throw new NotFoundException("Milestone not found or does not belong to you.");
        }
    }

    public void removeMilestone(int userId, int milestoneId) {
        if (!planDao.removeMilestone(userId, milestoneId)) {
            throw new NotFoundException("Milestone not found or does not belong to you.");
        }
    }
}
