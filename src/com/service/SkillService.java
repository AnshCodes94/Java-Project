package com.service;

import com.dao.SkillDao;
import com.model.Skill;
import com.model.UserSkill;
import com.util.NotFoundException;
import com.util.ValidationException;

import java.util.List;
import java.util.Map;

public class SkillService {
    private final SkillDao skillDao;

    public SkillService(SkillDao skillDao) {
        this.skillDao = skillDao;
    }

    public List<Map<String, Object>> getAllSkills() {
        return skillDao.findAllSkills().stream()
                .map(Skill::toMap)
                .toList();
    }

    public List<Map<String, Object>> getUserSkills(int userId) {
        return skillDao.findUserSkillsByUserId(userId).stream()
                .map(UserSkill::toMap)
                .toList();
    }

    public void addSkill(int userId, String skillName, String type) {
        String cleanName = skillName == null ? "" : skillName.trim();
        String cleanType = type == null ? "" : type.trim().toLowerCase();

        if (cleanName.isEmpty()) {
            throw new ValidationException("Skill name is required.");
        }
        if (!"teach".equals(cleanType) && !"learn".equals(cleanType)) {
            throw new ValidationException("Skill type must be 'teach' or 'learn'.");
        }
        skillDao.addUserSkill(userId, cleanName, cleanType);
    }

    public void removeSkill(int userId, int userSkillId) {
        if (userSkillId <= 0) {
            throw new ValidationException("Valid user_skill_id is required.");
        }
        boolean removed = skillDao.removeUserSkill(userId, userSkillId);
        if (!removed) {
            throw new NotFoundException("Skill entry not found for this user.");
        }
    }
}
