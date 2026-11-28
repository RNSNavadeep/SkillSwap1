package com.skillswap.service;

import com.skillswap.dto.MatchResultDTO;
import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.ProficiencyLevel;
import com.skillswap.enums.Role;
import com.skillswap.enums.SkillType;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.UserSkillRepository;
import com.skillswap.util.SkillNormalizationUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final ReviewRepository reviewRepository;
    private final ExchangeRepository exchangeRepository;

    public MatchingService(UserRepository userRepository,
                           UserSkillRepository userSkillRepository,
                           ReviewRepository reviewRepository,
                           ExchangeRepository exchangeRepository) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.reviewRepository = reviewRepository;
        this.exchangeRepository = exchangeRepository;
    }

    @Transactional(readOnly = true)
    public List<MatchResultDTO> findMatches(Long currentUserId,
                                            String query,
                                            Long categoryId,
                                            ProficiencyLevel proficiency,
                                            String location,
                                            Double minRating,
                                            String sortBy) {
        List<UserSkill> mySkills = userSkillRepository.findByUserIdWithSkill(currentUserId);
        List<UserSkill> myTeach = mySkills.stream().filter(s -> s.getSkillType() == SkillType.TEACH).toList();
        List<UserSkill> myLearn = mySkills.stream().filter(s -> s.getSkillType() == SkillType.LEARN).toList();

        Set<String> myTeachNorm = myTeach.stream()
                .map(s -> SkillNormalizationUtil.normalize(s.getSkill().getName()))
                .collect(Collectors.toSet());
        Set<String> myLearnNorm = myLearn.stream()
                .map(s -> SkillNormalizationUtil.normalize(s.getSkill().getName()))
                .collect(Collectors.toSet());
        Set<Long> myCategoryIds = mySkills.stream()
                .map(s -> s.getSkill().getCategory().getId())
                .collect(Collectors.toSet());

        List<User> candidates = userRepository.findByActiveTrueAndRoleAndIdNot(Role.ROLE_USER, currentUserId);
        List<MatchResultDTO> results = new ArrayList<>();

        for (User candidate : candidates) {
            List<UserSkill> candSkills = userSkillRepository.findByUserIdWithSkill(candidate.getId());
            List<UserSkill> candTeach = candSkills.stream().filter(s -> s.getSkillType() == SkillType.TEACH).toList();
            List<UserSkill> candLearn = candSkills.stream().filter(s -> s.getSkillType() == SkillType.LEARN).toList();

            MatchResultDTO dto = evaluateMatch(candidate, myTeachNorm, myLearnNorm, myCategoryIds, candTeach, candLearn);
            if (matchesFilters(dto, candSkills, query, categoryId, proficiency, location, minRating)) {
                results.add(dto);
            }
        }

        Comparator<MatchResultDTO> comparator = switch (sortBy != null ? sortBy : "best_match") {
            case "highest_rated" -> Comparator.comparingDouble(MatchResultDTO::getAverageRating).reversed()
                    .thenComparing(Comparator.comparingInt(MatchResultDTO::getMatchScore).reversed());
            case "most_experienced" -> Comparator.comparingLong(MatchResultDTO::getCompletedExchangesCount).reversed()
                    .thenComparing(Comparator.comparingInt(MatchResultDTO::getMatchScore).reversed());
            default -> Comparator.comparingInt(MatchResultDTO::getMatchScore).reversed()
                    .thenComparing(Comparator.comparingDouble(MatchResultDTO::getAverageRating).reversed());
        };

        results.sort(comparator);
        return results;
    }

    @Transactional(readOnly = true)
    public List<MatchResultDTO> getTopRecommendations(Long currentUserId, int limit) {
        return findMatches(currentUserId, null, null, null, null, null, "best_match")
                .stream()
                .filter(m -> m.getMatchScore() > 0)
                .limit(limit)
                .toList();
    }

    private MatchResultDTO evaluateMatch(User candidate,
                                         Set<String> myTeachNorm,
                                         Set<String> myLearnNorm,
                                         Set<Long> myCategoryIds,
                                         List<UserSkill> candTeach,
                                         List<UserSkill> candLearn) {
        List<String> youCanTeachThem = candLearn.stream()
                .filter(s -> myTeachNorm.contains(SkillNormalizationUtil.normalize(s.getSkill().getName())))
                .map(s -> s.getSkill().getName())
                .distinct()
                .toList();

        List<String> theyCanTeachYou = candTeach.stream()
                .filter(s -> myLearnNorm.contains(SkillNormalizationUtil.normalize(s.getSkill().getName())))
                .map(s -> s.getSkill().getName())
                .distinct()
                .toList();

        Set<Long> candCategoryIds = new HashSet<>();
        candTeach.forEach(s -> candCategoryIds.add(s.getSkill().getCategory().getId()));
        candLearn.forEach(s -> candCategoryIds.add(s.getSkill().getCategory().getId()));
        long sharedCategories = candCategoryIds.stream().filter(myCategoryIds::contains).count();

        boolean isMutual = !youCanTeachThem.isEmpty() && !theyCanTeachYou.isEmpty();
        boolean isOneWay = !isMutual && (!youCanTeachThem.isEmpty() || !theyCanTeachYou.isEmpty());

        int score;
        String label;
        String explanation;

        if (isMutual) {
            int extraPairs = Math.max(0, (youCanTeachThem.size() + theyCanTeachYou.size()) - 2);
            score = Math.min(98, 72 + (extraPairs * 8) + (int) Math.min(10, sharedCategories * 4));
            label = "Mutual Match";
            explanation = String.format(
                    "You can teach %s, and %s wants to learn %s. They can teach %s, which is one of your learning interests.",
                    String.join(", ", youCanTeachThem),
                    candidate.getFullName(),
                    String.join(", ", youCanTeachThem),
                    String.join(", ", theyCanTeachYou)
            );
        } else if (isOneWay) {
            int totalLinks = youCanTeachThem.size() + theyCanTeachYou.size();
            score = Math.min(68, 42 + ((totalLinks - 1) * 10) + (int) Math.min(8, sharedCategories * 3));
            label = "One-Way Match";
            if (!theyCanTeachYou.isEmpty()) {
                explanation = String.format(
                        "%s can teach %s, which matches your learning interests.",
                        candidate.getFullName(),
                        String.join(", ", theyCanTeachYou)
                );
            } else {
                explanation = String.format(
                        "You can teach %s, which %s wants to learn.",
                        String.join(", ", youCanTeachThem),
                        candidate.getFullName()
                );
            }
        } else if (sharedCategories > 0) {
            score = Math.min(32, 16 + (int) (sharedCategories * 6));
            label = "Category Overlap";
            explanation = "Shares similar skill categories with your profile. Add more skills to unlock direct matches.";
        } else {
            score = 10;
            label = "Community Peer";
            explanation = "Active SkillSwap peer available for custom skill exchange requests.";
        }

        Double avgRating = reviewRepository.findAverageRatingByUserId(candidate.getId());
        long reviewCount = reviewRepository.countByReviewedUserId(candidate.getId());
        long completedCount = exchangeRepository.countByParticipantIdAndStatuses(
                candidate.getId(), List.of(ExchangeStatus.COMPLETED)
        );

        MatchResultDTO dto = new MatchResultDTO();
        dto.setUser(candidate);
        dto.setTeachSkills(candTeach);
        dto.setLearnSkills(candLearn);
        dto.setMatchScore(score);
        dto.setMatchTypeLabel(label);
        dto.setMutualMatch(isMutual);
        dto.setOneWayMatch(isOneWay);
        dto.setExplanation(explanation);
        dto.setYouCanTeachThem(youCanTeachThem);
        dto.setTheyCanTeachYou(theyCanTeachYou);
        dto.setAverageRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        dto.setReviewCount(reviewCount);
        dto.setCompletedExchangesCount(completedCount);
        return dto;
    }

    private boolean matchesFilters(MatchResultDTO dto,
                                   List<UserSkill> candSkills,
                                   String query,
                                   Long categoryId,
                                   ProficiencyLevel proficiency,
                                   String location,
                                   Double minRating) {
        if (query != null && !query.isBlank()) {
            String q = query.trim().toLowerCase(Locale.ROOT);
            boolean nameMatch = dto.getUser().getFullName().toLowerCase(Locale.ROOT).contains(q);
            boolean skillOrCatMatch = candSkills.stream().anyMatch(us ->
                    us.getSkill().getName().toLowerCase(Locale.ROOT).contains(q)
                    || us.getSkill().getCategory().getName().toLowerCase(Locale.ROOT).contains(q)
            );
            if (!nameMatch && !skillOrCatMatch) {
                return false;
            }
        }

        if (categoryId != null) {
            boolean hasCategory = candSkills.stream()
                    .anyMatch(us -> us.getSkill().getCategory().getId().equals(categoryId));
            if (!hasCategory) {
                return false;
            }
        }

        if (proficiency != null) {
            boolean hasProficiency = dto.getTeachSkills().stream()
                    .anyMatch(us -> us.getProficiencyLevel() == proficiency);
            if (!hasProficiency) {
                return false;
            }
        }

        if (location != null && !location.isBlank()) {
            String loc = location.trim().toLowerCase(Locale.ROOT);
            if (!dto.getUser().getLocation().toLowerCase(Locale.ROOT).contains(loc)) {
                return false;
            }
        }

        if (minRating != null && minRating > 0) {
            if (dto.getAverageRating() < minRating) {
                return false;
            }
        }

        return true;
    }
}
