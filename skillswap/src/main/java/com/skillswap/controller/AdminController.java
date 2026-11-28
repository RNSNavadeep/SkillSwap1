package com.skillswap.controller;

import com.skillswap.dto.AdminCategoryForm;
import com.skillswap.entity.User;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.RequestStatus;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.AdminService;
import com.skillswap.service.SkillService;
import com.skillswap.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final SkillService skillService;
    private final UserService userService;

    public AdminController(AdminService adminService, SkillService skillService, UserService userService) {
        this.adminService = adminService;
        this.skillService = skillService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalUsers", adminService.getTotalUsers());
        model.addAttribute("activeUsers", adminService.getActiveUsers());
        model.addAttribute("totalSkills", adminService.getTotalSkills());
        model.addAttribute("totalRequests", adminService.getTotalRequests());
        model.addAttribute("activeExchanges", adminService.getActiveExchanges());
        model.addAttribute("completedExchanges", adminService.getCompletedExchanges());
        model.addAttribute("recentUsers", adminService.findUsers(null).stream().limit(5).toList());
        model.addAttribute("recentExchanges", adminService.getAllExchanges().stream().limit(5).toList());
        model.addAttribute("pageTitle", "Admin Dashboard");
        return "admin/admin-dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(@RequestParam(value = "q", required = false) String query, Model model) {
        model.addAttribute("users", adminService.findUsers(query));
        model.addAttribute("q", query);
        model.addAttribute("pageTitle", "User Management");
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userDetails(@PathVariable Long id, Model model) {
        User target = adminService.getUserDetails(id);
        model.addAttribute("targetUser", target);
        model.addAttribute("teachSkills", skillService.getUserSkillsByType(id, SkillType.TEACH));
        model.addAttribute("learnSkills", skillService.getUserSkillsByType(id, SkillType.LEARN));
        model.addAttribute("completedCount", userService.getCompletedExchangeCount(id));
        model.addAttribute("averageRating", userService.getAverageRating(id));
        model.addAttribute("pageTitle", "User Details");
        return "admin/user-details";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id,
                                   @AuthenticationPrincipal CustomUserDetails principal,
                                   RedirectAttributes redirectAttributes) {
        try {
            adminService.toggleUserActive(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "User account status updated.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/skills")
    public String manageSkills(Model model) {
        model.addAttribute("categories", adminService.getAllCategories());
        model.addAttribute("skills", adminService.getAllSkills());
        model.addAttribute("userSkills", adminService.getAllUserSkills());
        model.addAttribute("categoryForm", new AdminCategoryForm());
        model.addAttribute("pageTitle", "Skill Management");
        return "admin/skills";
    }

    @PostMapping("/categories")
    public String addCategory(@Valid @ModelAttribute("categoryForm") AdminCategoryForm form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", adminService.getAllCategories());
            model.addAttribute("skills", adminService.getAllSkills());
            model.addAttribute("userSkills", adminService.getAllUserSkills());
            model.addAttribute("pageTitle", "Skill Management");
            return "admin/skills";
        }
        try {
            adminService.createCategory(form);
            redirectAttributes.addFlashAttribute("successMessage", "Skill category created.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/skills";
    }

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.toggleCategoryActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Category status updated.");
        return "redirect:/admin/skills";
    }

    @GetMapping("/exchanges")
    public String manageExchanges(@RequestParam(value = "status", required = false) RequestStatus status, Model model) {
        model.addAttribute("requests", adminService.getExchangeRequestsByStatus(status));
        model.addAttribute("exchanges", adminService.getAllExchanges());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("pageTitle", "Exchange Management");
        return "admin/exchanges";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        long totalExchanges = adminService.getTotalExchanges();
        long completedExchanges = adminService.getCompletedExchanges();
        int completionRate = totalExchanges > 0 ? (int) Math.round((completedExchanges * 100.0) / totalExchanges) : 0;

        model.addAttribute("totalRegistrations", adminService.getTotalStudents());
        model.addAttribute("activeUsers", adminService.getActiveUsers());
        model.addAttribute("totalRequests", adminService.getTotalRequests());
        model.addAttribute("totalExchanges", totalExchanges);
        model.addAttribute("activeExchanges", adminService.getActiveExchanges());
        model.addAttribute("completedExchanges", completedExchanges);
        model.addAttribute("completionRate", completionRate);
        model.addAttribute("popularSkills", adminService.getPopularOfferedSkills());
        model.addAttribute("mostRequestedSkills", adminService.getMostRequestedSkills());
        model.addAttribute("pendingReqCount", adminService.getExchangeRequestsByStatus(RequestStatus.PENDING).size());
        model.addAttribute("acceptedReqCount", adminService.getExchangeRequestsByStatus(RequestStatus.ACCEPTED).size());
        model.addAttribute("rejectedReqCount", adminService.getExchangeRequestsByStatus(RequestStatus.REJECTED).size());
        model.addAttribute("cancelledReqCount", adminService.getExchangeRequestsByStatus(RequestStatus.CANCELLED).size());
        model.addAttribute("completedReqCount", adminService.getExchangeRequestsByStatus(RequestStatus.COMPLETED).size());
        model.addAttribute("inProgressExchangeCount", adminService.getAllExchanges().stream()
                .filter(e -> e.getStatus() == ExchangeStatus.IN_PROGRESS).count());
        model.addAttribute("pageTitle", "Reports & Analytics");
        return "admin/reports";
    }
}
