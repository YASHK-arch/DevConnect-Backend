package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;

/**
 * Request DTO representing a project member assignment by developer ID and role.
 * Defaults role to MEMBER when omitted/null.
 */
public class ProjectMemberRequest {

    private Long developerId;
    private ProjectMemberRole role;

    public ProjectMemberRequest() {}

    public ProjectMemberRequest(Long developerId, ProjectMemberRole role) {
        this.developerId = developerId;
        this.role = role;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
