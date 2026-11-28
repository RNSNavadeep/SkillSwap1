package com.skillswap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileUpdateRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "College or organization is required")
    @Size(max = 150)
    private String collegeOrOrganization;

    @NotBlank(message = "Location is required")
    @Size(max = 120)
    private String location;

    @Size(max = 1000, message = "Bio must be under 1000 characters")
    private String bio;

    @Size(max = 255)
    private String avatarUrl;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCollegeOrOrganization() { return collegeOrOrganization; }
    public void setCollegeOrOrganization(String collegeOrOrganization) { this.collegeOrOrganization = collegeOrOrganization; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
