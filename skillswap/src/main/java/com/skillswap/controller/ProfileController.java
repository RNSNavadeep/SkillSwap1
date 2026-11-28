package com.skillswap.controller;

import com.skillswap.dto.PasswordChangeRequest;
import com.skillswap.dto.ProfileUpdateRequest;
import com.skillswap.entity.User;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.SkillService;
import com.skillswap.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserService userService;
    private final SkillService skillService;
    private final ReviewRepository reviewRepository;

    public ProfileController(UserService userService,
                             SkillService skillService,
                             ReviewRepository reviewRepository) {
        this.userService = userService;
        this.skillService = skillService;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/profile")
    public String myProfile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        populateProfileModel(model, user, true);
        model.addAttribute("pageTitle", "My Profile");
        return "profile/profile";
    }

    @GetMapping("/users/{id}")
    public String publicProfile(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                Model model) {
        if (id.equals(principal.getId())) {
            return "redirect:/profile";
        }
        User user = userService.getById(id);
        populateProfileModel(model, user, false);
        model.addAttribute("pageTitle", user.getFullName());
        return "profile/public-profile";
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        ProfileUpdateRequest form = new ProfileUpdateRequest();
        form.setFullName(user.getFullName());
        form.setCollegeOrOrganization(user.getCollegeOrOrganization());
        form.setLocation(user.getLocation());
        form.setBio(user.getBio());
        form.setAvatarUrl(user.getAvatarUrl());

        model.addAttribute("profileForm", form);
        model.addAttribute("pageTitle", "Edit Profile");
        return "profile/edit-profile";
    }

    @PostMapping("/profile/edit")
    public String saveProfile(@AuthenticationPrincipal CustomUserDetails principal,
                              @Valid @ModelAttribute("profileForm") ProfileUpdateRequest form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Profile");
            return "profile/edit-profile";
        }
        userService.updateProfile(principal.getId(), form);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/profile";
    }

    @GetMapping("/settings")
    public String settingsPage(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.getById(principal.getId());
        model.addAttribute("profileUser", user);
        model.addAttribute("passwordForm", new PasswordChangeRequest());
        model.addAttribute("pageTitle", "Settings");
        return "profile/settings";
    }

    @PostMapping("/settings/password")
    public String updatePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("passwordForm") PasswordChangeRequest form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.getById(principal.getId());
        if (form.getNewPassword() != null && !form.getNewPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("profileUser", user);
            model.addAttribute("pageTitle", "Settings");
            return "profile/settings";
        }
        try {
            userService.changePassword(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
            return "redirect:/settings";
        } catch (BusinessValidationException ex) {
            model.addAttribute("profileUser", user);
            model.addAttribute("passwordError", ex.getMessage());
            model.addAttribute("pageTitle", "Settings");
            return "profile/settings";
        }
    }

    private void populateProfileModel(Model model, User user, boolean isSelf) {
        model.addAttribute("profileUser", user);
        model.addAttribute("teachSkills", skillService.getUserSkillsByType(user.getId(), SkillType.TEACH));
        model.addAttribute("learnSkills", skillService.getUserSkillsByType(user.getId(), SkillType.LEARN));
        model.addAttribute("completedCount", userService.getCompletedExchangeCount(user.getId()));
        model.addAttribute("averageRating", userService.getAverageRating(user.getId()));
        model.addAttribute("reviewCount", userService.getReviewCount(user.getId()));
        model.addAttribute("recentReviews", reviewRepository.findReceivedByUserId(user.getId()));
        model.addAttribute("isSelf", isSelf);
    }
}
