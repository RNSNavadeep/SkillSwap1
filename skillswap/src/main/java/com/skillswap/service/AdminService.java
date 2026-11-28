package com.skillswap.service;

import com.skillswap.dto.AdminCategoryForm;
import com.skillswap.dto.SkillStatDTO;
import com.skillswap.entity.*;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.RequestStatus;
import com.skillswap.enums.Role;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;

    public AdminService(UserRepository userRepository,
                        SkillCategoryRepository categoryRepository,
                        SkillRepository skillRepository,
                        UserSkillRepository userSkillRepository,
                        ExchangeRequestRepository requestRepository,
                        ExchangeRepository exchangeRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
    }

    @Transactional(readOnly = true)
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public long getTotalStudents() {
        return userRepository.countByRole(Role.ROLE_USER);
    }

    @Transactional(readOnly = true)
    public long getActiveUsers() {
        return userRepository.countByActiveTrue();
    }

    @Transactional(readOnly = true)
    public long getTotalSkills() {
        return skillRepository.count();
    }

    @Transactional(readOnly = true)
    public long getTotalRequests() {
        return requestRepository.count();
    }

    @Transactional(readOnly = true)
    public long getActiveExchanges() {
        return exchangeRepository.countByStatusIn(List.of(ExchangeStatus.ACCEPTED, ExchangeStatus.IN_PROGRESS));
    }

    @Transactional(readOnly = true)
    public long getCompletedExchanges() {
        return exchangeRepository.countByStatus(ExchangeStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public long getTotalExchanges() {
        return exchangeRepository.count();
    }

    @Transactional(readOnly = true)
    public List<User> findUsers(String query) {
        if (query != null && !query.isBlank()) {
            return userRepository.searchUsers(query.trim());
        }
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public User getUserDetails(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Transactional
    public void toggleUserActive(Long targetUserId, Long adminUserId) {
        if (targetUserId.equals(adminUserId)) {
            throw new BusinessValidationException("You cannot deactivate your own administrator account.");
        }
        User user = getUserDetails(targetUserId);
        user.setActive(!user.isActive());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<SkillCategory> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Skill> getAllSkills() {
        return skillRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<UserSkill> getAllUserSkills() {
        return userSkillRepository.findAllWithUserAndSkill();
    }

    @Transactional
    public SkillCategory createCategory(AdminCategoryForm form) {
        String cleanName = form.getName().trim();
        if (categoryRepository.findByNameIgnoreCase(cleanName).isPresent()) {
            throw new BusinessValidationException("A category with this name already exists.");
        }
        SkillCategory cat = new SkillCategory();
        cat.setName(cleanName);
        cat.setDescription(form.getDescription() != null ? form.getDescription().trim() : "");
        cat.setIconClass(form.getIconClass() != null && !form.getIconClass().isBlank() ? form.getIconClass().trim() : "bi-layers");
        cat.setActive(true);
        return categoryRepository.save(cat);
    }

    @Transactional
    public void toggleCategoryActive(Long categoryId) {
        SkillCategory cat = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        cat.setActive(!cat.isActive());
        categoryRepository.save(cat);
    }

    @Transactional(readOnly = true)
    public List<ExchangeRequest> getExchangeRequestsByStatus(RequestStatus status) {
        if (status != null) {
            return requestRepository.findAllByStatusWithDetails(status);
        }
        return requestRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public List<Exchange> getAllExchanges() {
        return exchangeRepository.findAllWithParticipants();
    }

    @Transactional(readOnly = true)
    public List<SkillStatDTO> getPopularOfferedSkills() {
        return toStatList(userSkillRepository.findTopSkillsByType(SkillType.TEACH));
    }

    @Transactional(readOnly = true)
    public List<SkillStatDTO> getMostRequestedSkills() {
        return toStatList(requestRepository.findMostRequestedSkills());
    }

    private List<SkillStatDTO> toStatList(List<Object[]> rows) {
        List<SkillStatDTO> result = new ArrayList<>();
        if (rows.isEmpty()) {
            return result;
        }
        long max = Math.max(1L, ((Number) rows.get(0)[1]).longValue());
        for (int i = 0; i < Math.min(8, rows.size()); i++) {
            String name = String.valueOf(rows.get(i)[0]);
            long count = ((Number) rows.get(i)[1]).longValue();
            int pct = (int) Math.round((count * 100.0) / max);
            result.add(new SkillStatDTO(name, count, pct));
        }
        return result;
    }
}
