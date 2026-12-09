package com.devconnect.DevConnect;

import com.devconnect.DevConnect.controller.DeveloperController;
import com.devconnect.DevConnect.controller.ProjectController;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DeveloperAndProjectControllerTest {

    @Mock
    private DeveloperService developerService;

    @Mock
    private ProjectService projectService;

    private MockMvc developerMockMvc;
    private MockMvc projectMockMvc;

    @BeforeEach
    void setUp() {
        developerMockMvc = MockMvcBuilders
                .standaloneSetup(new DeveloperController(developerService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        projectMockMvc = MockMvcBuilders
                .standaloneSetup(new ProjectController(projectService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createAndFetchDeveloperReturnsDtoContract() throws Exception {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(1L);
        response.setName("Jane Doe");
        response.setEmail("jane@example.com");
        response.setPhoneNumber("9876543210");
        response.setBio("Backend dev");
        response.setSkills(List.of("Java", "Spring Boot"));
        response.setOwnedProjectIds(List.of());
        response.setJoinedProjectIds(List.of());
        response.setCreatedAt(LocalDateTime.now());

        when(developerService.createDeveloper(any())).thenReturn(response);
        when(developerService.getDeveloperById(1L)).thenReturn(response);

        developerMockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Doe",
                                  "email": "jane@example.com",
                                  "phoneNumber": "9876543210",
                                  "bio": "Backend dev",
                                  "skills": ["Java", "Spring Boot"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.skills[0]").value("Java"));

        developerMockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jane@example.com"));
    }

    @Test
    void duplicateDeveloperReturnsConflictAndMissingReturnsNotFound() throws Exception {
        when(developerService.createDeveloper(any()))
                .thenThrow(new DuplicateResourceException("Developer with email already exists"));
        when(developerService.getDeveloperById(999L))
                .thenThrow(new ResourceNotFoundException("Developer not found with id: 999"));

        developerMockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Doe",
                                  "email": "jane@example.com",
                                  "phoneNumber": "9876543210",
                                  "bio": "Backend dev"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        developerMockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void projectEndpointsReturnBoundedSummaryDtos() throws Exception {
        ProjectResponse projectResponse = new ProjectResponse();
        projectResponse.setProjectId(10L);
        projectResponse.setProjectTitle("DevConnect");
        projectResponse.setProjectDescription("Platform");
        projectResponse.setSkills(List.of("Java"));
        projectResponse.setTechStack(List.of("Spring Boot"));
        projectResponse.setOwner(new DeveloperSummaryResponse(1L, "Jane Doe", "jane@example.com"));
        projectResponse.setMembers(List.of(
                new ProjectMemberResponse(2L, "John Smith", ProjectMemberRole.MEMBER, LocalDateTime.now())
        ));

        when(projectService.createProject(any())).thenReturn(projectResponse);
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(projectResponse));
        when(projectService.updateProject(eq(10L), any())).thenReturn(projectResponse);

        projectMockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect",
                                  "projectDescription": "Platform",
                                  "ownerId": 1,
                                  "skills": ["Java"],
                                  "techStack": ["Spring Boot"],
                                  "members": [{"developerId": 2, "role": "MEMBER"}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.owner.id").value(1))
                .andExpect(jsonPath("$.members[0].developerId").value(2));

        projectMockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectTitle").value("DevConnect"));

        projectMockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectDescription": "Updated"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));
    }
}
