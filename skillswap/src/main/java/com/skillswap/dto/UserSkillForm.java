package com.skillswap.dto;

import com.skillswap.enums.ProficiencyLevel;
import com.skillswap.enums.SkillType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UserSkillForm {

    private Long id;

    @NotBlank(message = "Skill name is required")
    @Size(max = 100, message = "Skill name must be under 100 characters")
    private String skillName;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotNull(message = "Skill type is required")
    private SkillType skillType = SkillType.TEACH;

    @NotNull(message = "Proficiency level is required")
    private ProficiencyLevel proficiencyLevel = ProficiencyLevel.INTERMEDIATE;

    @Size(max = 80, message = "Experience level must be under 80 characters")
    private String experienceLevel;

    @Size(max = 500, message = "Description or learning goal must be under 500 characters")
    private String descriptionOrGoal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public SkillType getSkillType() { return skillType; }
    public void setSkillType(SkillType skillType) { this.skillType = skillType; }

    public ProficiencyLevel getProficiencyLevel() { return proficiencyLevel; }
    public void setProficiencyLevel(ProficiencyLevel proficiencyLevel) { this.proficiencyLevel = proficiencyLevel; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public String getDescriptionOrGoal() { return descriptionOrGoal; }
    public void setDescriptionOrGoal(String descriptionOrGoal) { this.descriptionOrGoal = descriptionOrGoal; }
}
