package com.skillswap.controller;

import com.skillswap.dto.MatchResultDTO;
import com.skillswap.enums.ProficiencyLevel;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.MatchingService;
import com.skillswap.service.SkillService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class DiscoveryController {

    private final MatchingService matchingService;
    private final SkillService skillService;

    public DiscoveryController(MatchingService matchingService, SkillService skillService) {
        this.matchingService = matchingService;
        this.skillService = skillService;
    }

    @GetMapping("/discover")
    public String discover(@AuthenticationPrincipal CustomUserDetails principal,
                           @RequestParam(value = "q", required = false) String query,
                           @RequestParam(value = "categoryId", required = false) Long categoryId,
                           @RequestParam(value = "proficiency", required = false) ProficiencyLevel proficiency,
                           @RequestParam(value = "location", required = false) String location,
                           @RequestParam(value = "minRating", required = false) Double minRating,
                           @RequestParam(value = "sort", defaultValue = "best_match") String sort,
                           Model model) {
        List<MatchResultDTO> matches = matchingService.findMatches(
                principal.getId(), query, categoryId, proficiency, location, minRating, sort
        );

        model.addAttribute("matches", matches);
        model.addAttribute("categories", skillService.getActiveCategories());
        model.addAttribute("proficiencies", ProficiencyLevel.values());
        model.addAttribute("q", query);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedProficiency", proficiency);
        model.addAttribute("selectedLocation", location);
        model.addAttribute("selectedMinRating", minRating);
        model.addAttribute("selectedSort", sort);
        model.addAttribute("pageTitle", "Discover Skills");
        return "discovery/discover";
    }
}
