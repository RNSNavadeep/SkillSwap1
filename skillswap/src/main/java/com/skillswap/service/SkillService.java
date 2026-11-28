package com.skillswap.service;

import com.skillswap.dto.UserSkillForm;
import com.skillswap.entity.Skill;
import com.skillswap.entity.SkillCategory;
import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.SkillCategoryRepository;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.UserSkillRepository;
import com.skillswap.util.SkillNormalizationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SkillService {

    private final UserSkillRepository userSkillRepository;
    private final SkillRepository skillRepository;
    private final SkillCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public SkillService(UserSkillRepository userSkillRepository,
                        SkillRepository skillRepository,
                        SkillCategoryRepository categoryRepository,
                        UserRepository userRepository) {
        this.userSkillRepository = userSkillRepository;
        this.skillRepository = skillRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserSkill> getUserSkillsByType(Long userId, SkillType type) {
        return userSkillRepository.findByUserIdAndSkillTypeWithSkill(userId, type);
    }

    @Transactional(readOnly = true)
    public List<SkillCategory> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public UserSkill getOwnedUserSkill(Long userSkillId, Long currentUserId) {
        UserSkill userSkill = userSkillRepository.findById(userSkillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill entry not found."));
        if (!userSkill.getUser().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("You can only modify your own skills.");
        }
        return userSkill;
    }

    @Transactional
    public UserSkill addUserSkill(Long currentUserId, UserSkillForm form) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Skill skill = resolveOrCreateSkill(form.getSkillName(), form.getCategoryId());

        if (userSkillRepository.existsByUserIdAndSkillIdAndSkillType(currentUserId, skill.getId(), form.getSkillType())) {
            throw new BusinessValidationException(
                    "You have already added '" + skill.getName() + "' under " +
                    (form.getSkillType() == SkillType.TEACH ? "Skills I Can Teach" : "Skills I Want to Learn") + "."
            );
        }

        UserSkill userSkill = new UserSkill();
        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setSkillType(form.getSkillType());
        userSkill.setProficiencyLevel(form.getProficiencyLevel());
        userSkill.setExperienceLevel(form.getExperienceLevel() != null ? form.getExperienceLevel().trim() : "");
        userSkill.setDescriptionOrGoal(form.getDescriptionOrGoal() != null ? form.getDescriptionOrGoal().trim() : "");
        return userSkillRepository.save(userSkill);
    }

    @Transactional
    public UserSkill updateUserSkill(Long userSkillId, Long currentUserId, UserSkillForm form) {
        UserSkill existing = getOwnedUserSkill(userSkillId, currentUserId);
        Skill resolvedSkill = resolveOrCreateSkill(form.getSkillName(), form.getCategoryId());

        boolean skillOrTypeChanged = !existing.getSkill().getId().equals(resolvedSkill.getId())
                || existing.getSkillType() != form.getSkillType();

        if (skillOrTypeChanged && userSkillRepository.existsByUserIdAndSkillIdAndSkillType(
                currentUserId, resolvedSkill.getId(), form.getSkillType())) {
            throw new BusinessValidationException(
                    "Duplicate entry: '" + resolvedSkill.getName() + "' already exists in that skill list."
            );
        }

        existing.setSkill(resolvedSkill);
        existing.setSkillType(form.getSkillType());
        existing.setProficiencyLevel(form.getProficiencyLevel());
        existing.setExperienceLevel(form.getExperienceLevel() != null ? form.getExperienceLevel().trim() : "");
        existing.setDescriptionOrGoal(form.getDescriptionOrGoal() != null ? form.getDescriptionOrGoal().trim() : "");
        return userSkillRepository.save(existing);
    }

    @Transactional
    public void deleteUserSkill(Long userSkillId, Long currentUserId) {
        UserSkill existing = getOwnedUserSkill(userSkillId, currentUserId);
        userSkillRepository.delete(existing);
    }

    private Skill resolveOrCreateSkill(String rawSkillName, Long categoryId) {
        String cleanName = SkillNormalizationUtil.cleanDisplay(rawSkillName);
        String normalized = SkillNormalizationUtil.normalize(rawSkillName);
        if (normalized.isEmpty()) {
            throw new BusinessValidationException("Skill name cannot be empty.");
        }

        SkillCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Selected skill category does not exist."));

        return skillRepository.findByNormalizedName(normalized)
                .orElseGet(() -> {
                    Skill skill = new Skill();
                    skill.setName(cleanName);
                    skill.setNormalizedName(normalized);
                    skill.setCategory(category);
                    return skillRepository.save(skill);
                });
    }
}
