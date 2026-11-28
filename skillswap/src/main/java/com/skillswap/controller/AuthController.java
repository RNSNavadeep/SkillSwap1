package com.skillswap.controller;

import com.skillswap.dto.RegisterRequest;
import com.skillswap.enums.Role;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "registered", required = false) String registered,
                            Authentication authentication,
                            Model model) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals(Role.ROLE_ADMIN.name()));
            return isAdmin ? "redirect:/admin/dashboard" : "redirect:/dashboard";
        }

        if ("invalid".equals(error)) {
            model.addAttribute("loginError", "Invalid email or password. Please check your credentials and try again.");
        } else if ("disabled".equals(error)) {
            model.addAttribute("loginError", "Your account has been deactivated by an administrator.");
        } else if ("session".equals(error)) {
            model.addAttribute("loginError", "Your session expired. Please sign in again.");
        } else if (error != null) {
            model.addAttribute("loginError", "Unable to sign in. Please try again.");
        }

        if (logout != null) {
            model.addAttribute("logoutMessage", "You have been signed out safely.");
        }
        if (registered != null) {
            model.addAttribute("registeredMessage", "Account created successfully! Please sign in with your credentials.");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (registerRequest.getPassword() != null && !registerRequest.getPassword().isEmpty()
                && !registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            authService.registerStudent(registerRequest);
            redirectAttributes.addAttribute("registered", "true");
            return "redirect:/login";
        } catch (BusinessValidationException ex) {
            model.addAttribute("registrationError", ex.getMessage());
            return "auth/register";
        }
    }
}
