package com.skillswap.controller;

import com.skillswap.dto.ExchangeRequestForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeRequest;
import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;
import com.skillswap.enums.Role;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.ExchangeRequestService;
import com.skillswap.service.SkillService;
import com.skillswap.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/requests")
public class ExchangeRequestController {

    private final ExchangeRequestService requestService;
    private final UserService userService;
    private final SkillService skillService;

    public ExchangeRequestController(ExchangeRequestService requestService,
                                     UserService userService,
                                     SkillService skillService) {
        this.requestService = requestService;
        this.userService = userService;
        this.skillService = skillService;
    }

    @GetMapping("/new")
    public String requestForm(@RequestParam("receiverId") Long receiverId,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (receiverId.equals(principal.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You cannot send an exchange request to yourself.");
            return "redirect:/discover";
        }

        ExchangeRequestForm form = new ExchangeRequestForm();
        form.setReceiverId(receiverId);
        populateFormModel(model, principal.getId(), receiverId, form);
        return "requests/request-form";
    }

    @PostMapping
    public String submitRequest(@AuthenticationPrincipal CustomUserDetails principal,
                                @Valid @ModelAttribute("requestForm") ExchangeRequestForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormModel(model, principal.getId(), form.getReceiverId(), form);
            return "requests/request-form";
        }
        try {
            requestService.sendRequest(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Exchange request sent!");
            return "redirect:/requests/sent";
        } catch (BusinessValidationException ex) {
            model.addAttribute("requestError", ex.getMessage());
            populateFormModel(model, principal.getId(), form.getReceiverId(), form);
            return "requests/request-form";
        }
    }

    @GetMapping("/received")
    public String receivedRequests(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("requests", requestService.getReceivedRequests(principal.getId()));
        model.addAttribute("pageTitle", "Received Requests");
        return "requests/received";
    }

    @GetMapping("/sent")
    public String sentRequests(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("requests", requestService.getSentRequests(principal.getId()));
        model.addAttribute("pageTitle", "Sent Requests");
        return "requests/sent";
    }

    @GetMapping("/{id}")
    public String requestDetails(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 Model model) {
        boolean isAdmin = principal.getRole() == Role.ROLE_ADMIN;
        ExchangeRequest req = requestService.getAuthorizedDetails(id, principal.getId(), isAdmin);
        model.addAttribute("req", req);
        model.addAttribute("currentUserId", principal.getId());
        model.addAttribute("pageTitle", "Request Details");
        return "requests/details";
    }

    @PostMapping("/{id}/accept")
    public String acceptRequest(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            Exchange exchange = requestService.acceptRequest(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Request accepted! Your exchange is now active.");
            return "redirect:/exchanges/" + exchange.getId();
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/requests/received";
        }
    }

    @PostMapping("/{id}/reject")
    public String rejectRequest(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            requestService.rejectRequest(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Request rejected.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/requests/received";
    }

    @PostMapping("/{id}/cancel")
    public String cancelRequest(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            requestService.cancelRequest(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Request cancelled.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/requests/sent";
    }

    private void populateFormModel(Model model, Long senderId, Long receiverId, ExchangeRequestForm form) {
        User receiver = userService.getById(receiverId);
        List<UserSkill> myTeachSkills = skillService.getUserSkillsByType(senderId, SkillType.TEACH);
        List<UserSkill> theirTeachSkills = skillService.getUserSkillsByType(receiverId, SkillType.TEACH);

        model.addAttribute("receiver", receiver);
        model.addAttribute("myTeachSkills", myTeachSkills);
        model.addAttribute("theirTeachSkills", theirTeachSkills);
        model.addAttribute("requestForm", form);
        model.addAttribute("pageTitle", "Send Exchange Request");
    }
}
