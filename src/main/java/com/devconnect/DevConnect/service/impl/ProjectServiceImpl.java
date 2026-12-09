package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            ProjectMapper projectMapper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        String trimmedSkill = requireNonBlank(skill, "skill");
        return projectRepository.findBySkillIgnoreCase(trimmedSkill).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        String title = requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = requireNonBlank(request.getProjectDescription(), "projectDescription");
        Long ownerId = requireNonNull(request.getOwnerId(), "ownerId");

        Developer owner = findDeveloperOrThrow(ownerId, "ownerId");
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(title, ownerId)) {
            throw new DuplicateResourceException(
                    "Project with title '" + title + "' already exists for owner id " + ownerId
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(description);
        project.setProjectOwner(owner);
        project.setGitHubUrl(trimOrNull(request.getGitHubUrl()));
        project.setSkills(skillResolver.normalizeSkillNames(request.getSkills()));
        project.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        reconcileMembers(project, request.getMembers());

        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        Project existing = findProjectOrThrow(projectId);

        String title = requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = requireNonBlank(request.getProjectDescription(), "projectDescription");
        Long ownerId = requireNonNull(request.getOwnerId(), "ownerId");

        Developer owner = findDeveloperOrThrow(ownerId, "ownerId");
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(title, ownerId, projectId)) {
            throw new DuplicateResourceException(
                    "Project with title '" + title + "' already exists for owner id " + ownerId
            );
        }

        existing.setProjectTitle(title);
        existing.setProjectDescription(description);
        existing.setProjectOwner(owner);
        existing.setGitHubUrl(trimOrNull(request.getGitHubUrl()));
        existing.setSkills(skillResolver.normalizeSkillNames(request.getSkills()));
        existing.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        reconcileMembers(existing, request.getMembers());

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        Project existing = findProjectOrThrow(projectId);

        String effectiveTitle = existing.getProjectTitle();
        if (request.isProjectTitleProvided()) {
            effectiveTitle = requireNonBlank(request.getProjectTitle(), "projectTitle");
        }

        Developer effectiveOwner = existing.getProjectOwner();
        if (request.isOwnerIdProvided()) {
            Long ownerId = requireNonNull(request.getOwnerId(), "ownerId");
            effectiveOwner = findDeveloperOrThrow(ownerId, "ownerId");
        }

        if ((request.isProjectTitleProvided() || request.isOwnerIdProvided())
                && projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                        effectiveTitle, effectiveOwner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Project with title '" + effectiveTitle + "' already exists for owner id " + effectiveOwner.getId()
            );
        }

        existing.setProjectTitle(effectiveTitle);
        existing.setProjectOwner(effectiveOwner);

        if (request.isProjectDescriptionProvided()) {
            existing.setProjectDescription(requireNonBlank(request.getProjectDescription(), "projectDescription"));
        }
        if (request.isGitHubUrlProvided()) {
            existing.setGitHubUrl(trimOrNull(request.getGitHubUrl()));
        }
        if (request.isSkillsProvided()) {
            existing.setSkills(skillResolver.normalizeSkillNames(request.getSkills()));
        }
        if (request.isTechStackProvided()) {
            existing.setTechStack(skillResolver.resolveSkills(request.getTechStack()));
        }
        if (request.isMembersProvided()) {
            reconcileMembers(existing, request.getMembers());
        }

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponse(saved);
    }

    /**
     * Reconciles project members in place so retained memberships keep their joinedAt
     * timestamp and removed entries are deleted cleanly without unique-constraint flush conflicts.
     */
    private void reconcileMembers(Project project, List<ProjectMemberRequest> memberRequests) {
        Map<Long, ProjectMemberRole> requestedRoles = new LinkedHashMap<>();
        if (memberRequests != null) {
            for (ProjectMemberRequest memberRequest : memberRequests) {
                if (memberRequest == null || memberRequest.getDeveloperId() == null) {
                    throw new BadRequestException("Each member entry must specify a non-null 'developerId'");
                }
                Long devId = memberRequest.getDeveloperId();
                if (requestedRoles.containsKey(devId)) {
                    throw new DuplicateResourceException("Duplicate member developerId in request: " + devId);
                }
                ProjectMemberRole role = memberRequest.getRole() != null
                        ? memberRequest.getRole()
                        : ProjectMemberRole.MEMBER;
                requestedRoles.put(devId, role);
            }
        }

        List<ProjectMember> currentMembers = project.getMembers();
        if (currentMembers == null) {
            currentMembers = new ArrayList<>();
            project.setMembers(currentMembers);
        }

        currentMembers.removeIf(existingMember ->
                !requestedRoles.containsKey(existingMember.getDeveloper().getId()));

        Map<Long, ProjectMember> existingByDevId = new LinkedHashMap<>();
        for (ProjectMember existingMember : currentMembers) {
            existingByDevId.put(existingMember.getDeveloper().getId(), existingMember);
        }

        for (Map.Entry<Long, ProjectMemberRole> entry : requestedRoles.entrySet()) {
            Long devId = entry.getKey();
            ProjectMemberRole role = entry.getValue();
            ProjectMember existingMember = existingByDevId.get(devId);
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                Developer memberDev = findDeveloperOrThrow(devId, "members.developerId");
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(memberDev);
                newMember.setRole(role);
                currentMembers.add(newMember);
            }
        }
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId, String fieldName) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer not found for " + fieldName + " with id: " + developerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException("Field '" + fieldName + "' is required and must not be blank");
        }
        return value.trim();
    }

    private Long requireNonNull(Long value, String fieldName) {
        if (value == null) {
            throw new BadRequestException("Field '" + fieldName + "' is required");
        }
        return value;
    }

    private String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }
}
