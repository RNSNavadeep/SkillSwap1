package com.skillswap.controller;

import com.skillswap.dto.ExchangeProgressForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeRequest;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.Role;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.ExchangeRequestService;
import com.skillswap.service.ExchangeService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/exchanges")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private final ExchangeRequestService requestService;
    private final ReviewRepository reviewRepository;

    public ExchangeController(ExchangeService exchangeService,
                              ExchangeRequestService requestService,
                              ReviewRepository reviewRepository) {
        this.exchangeService = exchangeService;
        this.requestService = requestService;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping
    public String myExchanges(@AuthenticationPrincipal CustomUserDetails principal,
                              @RequestParam(value = "tab", defaultValue = "all") String tab,
                              Model model) {
        Long userId = principal.getId();
        List<Exchange> allExchanges = exchangeService.getExchangesForUser(userId, "all");
        List<Exchange> filteredExchanges = exchangeService.getExchangesForUser(userId, tab);
        List<ExchangeRequest> pendingRequests = requestService.getPendingRequestsForUser(userId);

        long activeCount = allExchanges.stream()
                .filter(e -> e.getStatus() == ExchangeStatus.ACCEPTED || e.getStatus() == ExchangeStatus.IN_PROGRESS)
                .count();
        long completedCount = allExchanges.stream()
                .filter(e -> e.getStatus() == ExchangeStatus.COMPLETED)
                .count();

        model.addAttribute("exchanges", filteredExchanges);
        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("currentUserId", userId);
        model.addAttribute("tab", tab);
        model.addAttribute("totalCount", allExchanges.size());
        model.addAttribute("pendingCount", pendingRequests.size());
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("pageTitle", "My Exchanges");
        return "exchanges/my-exchanges";
    }

    @GetMapping("/{id}")
    public String exchangeDetails(@PathVariable Long id,
                                  @AuthenticationPrincipal CustomUserDetails principal,
                                  Model model) {
        boolean isAdmin = principal.getRole() == Role.ROLE_ADMIN;
        Exchange exchange = exchangeService.getAuthorizedExchange(id, principal.getId(), isAdmin);

        ExchangeProgressForm progressForm = new ExchangeProgressForm();
        progressForm.setProgressPercent(exchange.getProgressPercent());
        progressForm.setProgressNote(exchange.getProgressNote());

        boolean alreadyReviewed = reviewRepository.existsByExchangeIdAndReviewerId(exchange.getId(), principal.getId());

        model.addAttribute("exchange", exchange);
        model.addAttribute("currentUserId", principal.getId());
        model.addAttribute("progressForm", progressForm);
        model.addAttribute("alreadyReviewed", alreadyReviewed);
        model.addAttribute("exchangeReviews", reviewRepository.findByExchangeId(exchange.getId()));
        model.addAttribute("pageTitle", "Exchange Details");
        return "exchanges/exchange-details";
    }

    @PostMapping("/{id}/start")
    public String startExchange(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            exchangeService.startExchange(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Exchange marked as In Progress.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/exchanges/" + id;
    }

    @PostMapping("/{id}/progress")
    public String updateProgress(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("progressForm") ExchangeProgressForm form,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Progress must be between 0% and 100%.");
            return "redirect:/exchanges/" + id;
        }
        try {
            exchangeService.updateProgress(id, principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Exchange progress updated.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/exchanges/" + id;
    }

    @PostMapping("/{id}/confirm-complete")
    public String confirmCompletion(@PathVariable Long id,
                                    @AuthenticationPrincipal CustomUserDetails principal,
                                    RedirectAttributes redirectAttributes) {
        try {
            Exchange updated = exchangeService.confirmCompletion(id, principal.getId());
            if (updated.getStatus() == ExchangeStatus.COMPLETED) {
                redirectAttributes.addFlashAttribute("successMessage", "Exchange completed! Both participants confirmed.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Completion confirmed on your side. Waiting for your partner to confirm.");
            }
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/exchanges/" + id;
    }
}
