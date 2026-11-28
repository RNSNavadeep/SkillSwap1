package com.skillswap.controller;

import com.skillswap.dto.UserSkillForm;
import com.skillswap.entity.UserSkill;
import com.skillswap.enums.ProficiencyLevel;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public String mySkills(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("teachSkills", skillService.getUserSkillsByType(principal.getId(), SkillType.TEACH));
        model.addAttribute("learnSkills", skillService.getUserSkillsByType(principal.getId(), SkillType.LEARN));
        model.addAttribute("pageTitle", "My Skills");
        return "skills/my-skills";
    }

    @GetMapping("/new")
    public String newSkillForm(@RequestParam(value = "type", required = false) SkillType type, Model model) {
        UserSkillForm form = new UserSkillForm();
        if (type != null) {
            form.setSkillType(type);
        }
        populateFormModel(model, form, false, "Add Skill");
        return "skills/skill-form";
    }

    @PostMapping
    public String createSkill(@AuthenticationPrincipal CustomUserDetails principal,
                              @Valid @ModelAttribute("skillForm") UserSkillForm form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormModel(model, form, false, "Add Skill");
            return "skills/skill-form";
        }
        try {
            skillService.addUserSkill(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Skill added to your profile.");
            return "redirect:/skills";
        } catch (BusinessValidationException ex) {
            model.addAttribute("skillError", ex.getMessage());
            populateFormModel(model, form, false, "Add Skill");
            return "skills/skill-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editSkillForm(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                Model model) {
        UserSkill existing = skillService.getOwnedUserSkill(id, principal.getId());
        UserSkillForm form = new UserSkillForm();
        form.setId(existing.getId());
        form.setSkillName(existing.getSkill().getName());
        form.setCategoryId(existing.getSkill().getCategory().getId());
        form.setSkillType(existing.getSkillType());
        form.setProficiencyLevel(existing.getProficiencyLevel());
        form.setExperienceLevel(existing.getExperienceLevel());
        form.setDescriptionOrGoal(existing.getDescriptionOrGoal());

        populateFormModel(model, form, true, "Edit Skill");
        return "skills/skill-form";
    }

    @PostMapping("/{id}/edit")
    public String updateSkill(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              @Valid @ModelAttribute("skillForm") UserSkillForm form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            populateFormModel(model, form, true, "Edit Skill");
            return "skills/skill-form";
        }
        try {
            skillService.updateUserSkill(id, principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Skill updated successfully.");
            return "redirect:/skills";
        } catch (BusinessValidationException ex) {
            model.addAttribute("skillError", ex.getMessage());
            populateFormModel(model, form, true, "Edit Skill");
            return "skills/skill-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteSkill(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              RedirectAttributes redirectAttributes) {
        skillService.deleteUserSkill(id, principal.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Skill removed from your profile.");
        return "redirect:/skills";
    }

    private void populateFormModel(Model model, UserSkillForm form, boolean isEdit, String title) {
        model.addAttribute("skillForm", form);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("categories", skillService.getActiveCategories());
        model.addAttribute("skillTypes", SkillType.values());
        model.addAttribute("proficiencies", ProficiencyLevel.values());
        model.addAttribute("pageTitle", title);
    }
}
