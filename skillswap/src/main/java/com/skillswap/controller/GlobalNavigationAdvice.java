package com.skillswap.controller;

import com.skillswap.dto.SidebarNavDTO;
import com.skillswap.entity.User;
import com.skillswap.repository.UserRepository;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.SidebarNavService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalNavigationAdvice {

    private final UserRepository userRepository;
    private final SidebarNavService sidebarNavService;

    public GlobalNavigationAdvice(UserRepository userRepository, SidebarNavService sidebarNavService) {
        this.userRepository = userRepository;
        this.sidebarNavService = sidebarNavService;
    }

    @ModelAttribute("navUser")
    public User populateNavUser(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails principal) {
            return userRepository.findById(principal.getId()).orElse(null);
        }
        return null;
    }

    @ModelAttribute("navCounts")
    public SidebarNavDTO populateNavCounts(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails principal) {
            return sidebarNavService.getCountsForUser(principal.getId());
        }
        return new SidebarNavDTO();
    }

    @ModelAttribute("currentUri")
    public String populateCurrentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("activeTab")
    public String populateActiveTab(HttpServletRequest request) {
        return request.getParameter("tab");
    }
}
