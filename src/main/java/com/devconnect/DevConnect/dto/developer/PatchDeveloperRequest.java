package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Request DTO for partial update of a developer profile (PATCH /api/v1/developers/{id}).
 * <p>
 * Presence tracking via setter flags distinguishes omitted JSON fields from explicit null values:
 * - Omitted fields remain unchanged.
 * - Explicit null on nullable fields (city, yearsOfExperience, githubUrl, linkedInUrl) clears them to null;
 *   explicit null or empty list on skills clears all skills.
 * - Explicit null or blank on non-nullable fields (name, email, phoneNumber, bio) is rejected with 400 Bad Request.
 */
public class PatchDeveloperRequest {

    private String name;
    private boolean nameProvided;

    private String email;
    private boolean emailProvided;

    private String phoneNumber;
    private boolean phoneNumberProvided;

    private String bio;
    private boolean bioProvided;

    private String city;
    private boolean cityProvided;

    private List<String> skills;
    private boolean skillsProvided;

    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    private String githubUrl;
    private boolean githubUrlProvided;

    private String linkedInUrl;
    private boolean linkedInUrlProvided;

    public PatchDeveloperRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    public boolean isCityProvided() {
        return cityProvided;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsProvided = true;
    }

    public boolean isSkillsProvided() {
        return skillsProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }
}
