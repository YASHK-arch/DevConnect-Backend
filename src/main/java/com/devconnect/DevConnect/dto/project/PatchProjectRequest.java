package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request DTO for partial update of a project (PATCH /api/v1/projects/{projectId}).
 * <p>
 * Presence tracking via setter flags distinguishes omitted fields from explicit null values:
 * - Omitted fields remain unchanged.
 * - Explicit null on gitHubUrl clears it to null; explicit null or empty list on skills, techStack,
 *   or members clears that collection.
 * - Explicit null or blank on required fields (projectTitle, projectDescription, ownerId)
 *   is rejected with 400 Bad Request.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private boolean projectTitleProvided;

    private String projectDescription;
    private boolean projectDescriptionProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    private List<String> skills;
    private boolean skillsProvided;

    private List<String> techStack;
    private boolean techStackProvided;

    private String gitHubUrl;
    private boolean gitHubUrlProvided;

    private List<ProjectMemberRequest> members;
    private boolean membersProvided;

    public PatchProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public boolean isProjectTitleProvided() {
        return projectTitleProvided;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionProvided = true;
    }

    public boolean isProjectDescriptionProvided() {
        return projectDescriptionProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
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

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackProvided = true;
    }

    public boolean isTechStackProvided() {
        return techStackProvided;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public boolean isGitHubUrlProvided() {
        return gitHubUrlProvided;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
        this.membersProvided = true;
    }

    public boolean isMembersProvided() {
        return membersProvided;
    }
}
