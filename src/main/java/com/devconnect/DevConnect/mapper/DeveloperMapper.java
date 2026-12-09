package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps Developer entities to response DTOs without exposing persistence entities.
 */
@Component
public class DeveloperMapper {

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setGithubUrl(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = developer.getSkills() == null
                ? Collections.emptyList()
                : developer.getSkills().stream()
                .map(Skill::getName)
                .toList();
        response.setSkills(skillNames);

        List<Long> ownedProjectIds = developer.getOwnedProjects() == null
                ? Collections.emptyList()
                : developer.getOwnedProjects().stream()
                .map(Project::getProjectId)
                .toList();
        response.setOwnedProjectIds(ownedProjectIds);

        List<Long> joinedProjectIds = developer.getJoinedProjects() == null
                ? Collections.emptyList()
                : developer.getJoinedProjects().stream()
                .map(ProjectMember::getProject)
                .map(Project::getProjectId)
                .distinct()
                .toList();
        response.setJoinedProjectIds(joinedProjectIds);

        return response;
    }

    public DeveloperSummaryResponse toSummaryResponse(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail()
        );
    }
}
