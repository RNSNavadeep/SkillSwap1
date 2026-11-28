package com.skillswap.controller;

import com.skillswap.dto.ReviewForm;
import com.skillswap.entity.Exchange;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.ReviewService;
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
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @GetMapping
    public String reviewsPage(@AuthenticationPrincipal CustomUserDetails principal,
                              @RequestParam(value = "exchangeId", required = false) Long exchangeId,
                              Model model) {
        ReviewForm form = new ReviewForm();
        if (exchangeId != null) {
            form.setExchangeId(exchangeId);
        }
        populateReviewsModel(model, principal.getId(), form);
        return "reviews/reviews";
    }

    @PostMapping
    public String submitReview(@AuthenticationPrincipal CustomUserDetails principal,
                               @Valid @ModelAttribute("reviewForm") ReviewForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReviewsModel(model, principal.getId(), form);
            return "reviews/reviews";
        }
        try {
            reviewService.submitReview(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Review submitted successfully!");
            return "redirect:/reviews";
        } catch (BusinessValidationException ex) {
            model.addAttribute("reviewError", ex.getMessage());
            populateReviewsModel(model, principal.getId(), form);
            return "reviews/reviews";
        }
    }

    private void populateReviewsModel(Model model, Long userId, ReviewForm form) {
        List<Exchange> reviewable = reviewService.getReviewableCompletedExchanges(userId);
        model.addAttribute("reviewableExchanges", reviewable);
        model.addAttribute("reviewsReceived", reviewService.getReviewsReceived(userId));
        model.addAttribute("reviewsGiven", reviewService.getReviewsGiven(userId));
        model.addAttribute("averageRating", userService.getAverageRating(userId));
        model.addAttribute("currentUserId", userId);
        model.addAttribute("reviewForm", form);
        model.addAttribute("pageTitle", "Reviews & Ratings");
    }
}
