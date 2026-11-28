package com.skillswap.controller;

import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.Role;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PublicController {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final ExchangeRepository exchangeRepository;

    public PublicController(UserRepository userRepository,
                            SkillRepository skillRepository,
                            ExchangeRepository exchangeRepository) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.exchangeRepository = exchangeRepository;
    }

    @GetMapping({"/", "/landing"})
    public String landing(Model model) {
        model.addAttribute("totalStudents", userRepository.countByRole(Role.ROLE_USER));
        model.addAttribute("totalSkills", skillRepository.count());
        model.addAttribute("completedExchanges", exchangeRepository.countByStatus(ExchangeStatus.COMPLETED));
        return "auth/landing";
    }

    @RequestMapping("/access-denied")
    public String accessDenied(Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("statusCode", 403);
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage", "You do not have permission to view this page.");
        return "error/403";
    }
}
