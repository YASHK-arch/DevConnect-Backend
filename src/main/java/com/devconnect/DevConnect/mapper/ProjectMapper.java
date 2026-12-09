package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Maps Project entities to response DTOs using bounded summary DTOs for owner and members.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());

        response.setSkills(project.getSkills() == null
                ? Collections.emptyList()
                : List.copyOf(project.getSkills()));

        List<String> techStackNames = project.getTechStack() == null
                ? Collections.emptyList()
                : project.getTechStack().stream()
                .map(Skill::getName)
                .toList();
        response.setTechStack(techStackNames);

        response.setOwner(developerMapper.toSummaryResponse(project.getProjectOwner()));

        List<ProjectMemberResponse> memberResponses = project.getMembers() == null
                ? Collections.emptyList()
                : project.getMembers().stream()
                .map(this::toMemberResponse)
                .toList();
        response.setMembers(memberResponses);

        return response;
    }

    private ProjectMemberResponse toMemberResponse(ProjectMember member) {
        return new ProjectMemberResponse(
                member.getDeveloper().getId(),
                member.getDeveloper().getName(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}
