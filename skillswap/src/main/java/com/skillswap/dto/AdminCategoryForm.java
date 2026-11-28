package com.skillswap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminCategoryForm {

    @NotBlank(message = "Category name is required")
    @Size(max = 80, message = "Category name must be under 80 characters")
    private String name;

    @Size(max = 255, message = "Description must be under 255 characters")
    private String description;

    @Size(max = 60)
    private String iconClass = "bi-layers";

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconClass() { return iconClass; }
    public void setIconClass(String iconClass) { this.iconClass = iconClass; }
}
