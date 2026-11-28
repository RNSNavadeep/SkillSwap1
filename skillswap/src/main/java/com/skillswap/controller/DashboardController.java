package com.skillswap.controller;

import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeRequest;
import com.skillswap.entity.User;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.SkillType;
import com.skillswap.repository.UserSkillRepository;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final UserService userService;
    private final UserSkillRepository userSkillRepository;
    private final MatchingService matchingService;
    private final ExchangeService exchangeService;
    private final ExchangeRequestService requestService;
    private final NotificationService notificationService;

    public DashboardController(UserService userService,
                               UserSkillRepository userSkillRepository,
                               MatchingService matchingService,
                               ExchangeService exchangeService,
                               ExchangeRequestService requestService,
                               NotificationService notificationService) {
        this.userService = userService;
        this.userSkillRepository = userSkillRepository;
        this.matchingService = matchingService;
        this.exchangeService = exchangeService;
        this.requestService = requestService;
        this.notificationService = notificationService;
    }

    @GetMapping("/dashboard")
    public String studentDashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Long userId = principal.getId();
        User currentUser = userService.getById(userId);

        long skillsOffered = userSkillRepository.countByUserIdAndSkillType(userId, SkillType.TEACH);
        long skillsWanted = userSkillRepository.countByUserIdAndSkillType(userId, SkillType.LEARN);

        List<Exchange> allExchanges = exchangeService.getExchangesForUser(userId, "all");
        List<Exchange> activeExchanges = allExchanges.stream()
                .filter(e -> e.getStatus() == ExchangeStatus.ACCEPTED || e.getStatus() == ExchangeStatus.IN_PROGRESS)
                .toList();
        List<Exchange> completedExchanges = allExchanges.stream()
                .filter(e -> e.getStatus() == ExchangeStatus.COMPLETED)
                .toList();
        List<ExchangeRequest> recentRequests = requestService.getReceivedRequests(userId)
                .stream()
                .limit(3)
                .toList();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("skillsOfferedCount", skillsOffered);
        model.addAttribute("skillsWantedCount", skillsWanted);
        model.addAttribute("activeExchangesCount", activeExchanges.size());
        model.addAttribute("completedExchangesCount", completedExchanges.size());

        model.addAttribute("recommendedMatches", matchingService.getTopRecommendations(userId, 3));
        model.addAttribute("recentRequests", recentRequests);
        model.addAttribute("activeExchanges", activeExchanges.stream().limit(3).toList());
        model.addAttribute("completedExchanges", completedExchanges.stream().limit(3).toList());
        model.addAttribute("recentNotifications", notificationService.getRecentNotifications(userId));
        model.addAttribute("pageTitle", "Dashboard");
        return "dashboard/dashboard";
    }
}
