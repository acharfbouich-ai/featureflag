package com.example.featureflag.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.featureflag.common.ConflictException;
import com.example.featureflag.common.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EnvironmentRepository environmentRepository;

    @InjectMocks
    private ProjectService projectService;

    // --- createProject ---

    @Test
    void createProject_shouldSaveAndReturnProjectResponse() {
        // Arrange
        CreateProjectRequest request = new CreateProjectRequest("shop-app", "Shop App");
        Instant createdAt = Instant.parse("2026-12-29T13:48:45Z");
        Project savedProject = new Project("shop-app", "Shop App", createdAt);
        ReflectionTestUtils.setField(savedProject, "id", 1L);

        when(projectRepository.existsByProjectKey("shop-app")).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        // Act
        ProjectResponse response = projectService.createProject(request);

        // Assert
        assertEquals(1L, response.id());
        assertEquals("shop-app", response.projectKey());
        assertEquals("Shop App", response.name());
        assertEquals(createdAt, response.createdAt());

        verify(projectRepository).existsByProjectKey("shop-app");
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void createProject_shouldThrowConflictException_whenProjectKeyAlreadyExists() {
        // Arrange
        CreateProjectRequest request = new CreateProjectRequest("shop-app", "Shop App");
        when(projectRepository.existsByProjectKey("shop-app")).thenReturn(true);

        // Act & Assert
        ConflictException ex = assertThrows(
                ConflictException.class,
                () -> projectService.createProject(request)
        );
        assertEquals("Project key already exists: shop-app", ex.getMessage());

        verify(projectRepository).existsByProjectKey("shop-app");
        verify(projectRepository, never()).save(any(Project.class));
    }

    // --- getProject ---

    @Test
    void getProject_shouldReturnProjectResponse_whenProjectExists() {
        // Arrange
        Instant createdAt = Instant.parse("2026-12-29T13:48:45Z");
        Project project = new Project("shop-app", "Shop App", createdAt);
        ReflectionTestUtils.setField(project, "id", 1L);

        when(projectRepository.findByProjectKey("shop-app")).thenReturn(Optional.of(project));

        // Act
        ProjectResponse response = projectService.getProject("shop-app");

        // Assert
        assertEquals(1L, response.id());
        assertEquals("shop-app", response.projectKey());
        assertEquals("Shop App", response.name());
        assertEquals(createdAt, response.createdAt());

        verify(projectRepository).findByProjectKey("shop-app");
    }

    @Test
    void getProject_shouldThrowResourceNotFoundException_whenProjectDoesNotExist() {
        // Arrange
        when(projectRepository.findByProjectKey("unknown")).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.getProject("unknown")
        );
        assertEquals("Project not found with key: unknown", ex.getMessage());

        verify(projectRepository).findByProjectKey("unknown");
    }

    // --- listProjects ---

    @Test
    void listProjects_shouldReturnMappedProjectResponses() {
        // Arrange
        Instant createdAt1 = Instant.parse("2026-12-29T10:00:00Z");
        Instant createdAt2 = Instant.parse("2026-12-29T11:00:00Z");

        Project project1 = new Project("shop-app", "Shop App", createdAt1);
        ReflectionTestUtils.setField(project1, "id", 1L);

        Project project2 = new Project("billing-api", "Billing API", createdAt2);
        ReflectionTestUtils.setField(project2, "id", 2L);

        when(projectRepository.findAll()).thenReturn(List.of(project1, project2));

        // Act
        List<ProjectResponse> responses = projectService.listProjects();

        // Assert
        assertEquals(2, responses.size());

        assertEquals(1L, responses.get(0).id());
        assertEquals("shop-app", responses.get(0).projectKey());
        assertEquals("Shop App", responses.get(0).name());
        assertEquals(createdAt1, responses.get(0).createdAt());

        assertEquals(2L, responses.get(1).id());
        assertEquals("billing-api", responses.get(1).projectKey());
        assertEquals("Billing API", responses.get(1).name());
        assertEquals(createdAt2, responses.get(1).createdAt());

        verify(projectRepository).findAll();
    }

    @Test
    void listProjects_shouldReturnEmptyList_whenNoProjectsExist() {
        // Arrange
        when(projectRepository.findAll()).thenReturn(List.of());

        // Act
        List<ProjectResponse> responses = projectService.listProjects();

        // Assert
        assertTrue(responses.isEmpty());
        verify(projectRepository).findAll();
    }

    // --- createEnvironment ---

    @Test
    void createEnvironment_shouldSaveAndReturnEnvironmentResponse() {
        // Arrange
        CreateEnvironmentRequest request = new CreateEnvironmentRequest("prod", "Production");
        Project project = new Project("shop-app", "Shop App", Instant.parse("2026-12-29T13:48:45Z"));
        ReflectionTestUtils.setField(project, "id", 1L);

        Environment savedEnv = new Environment("prod", "Production", project);
        ReflectionTestUtils.setField(savedEnv, "id", 10L);

        when(projectRepository.findByProjectKey("shop-app")).thenReturn(Optional.of(project));
        when(environmentRepository.existsByProjectIdAndEnvKey(1L, "prod")).thenReturn(false);
        when(environmentRepository.save(any(Environment.class))).thenReturn(savedEnv);

        // Act
        EnvironmentResponse response = projectService.createEnvironment("shop-app", request);

        // Assert
        assertEquals(10L, response.id());
        assertEquals("prod", response.envKey());
        assertEquals("Production", response.name());
        assertEquals("shop-app", response.projectKey());

        verify(projectRepository).findByProjectKey("shop-app");
        verify(environmentRepository).existsByProjectIdAndEnvKey(1L, "prod");
        verify(environmentRepository).save(any(Environment.class));
    }

    @Test
    void createEnvironment_shouldThrowResourceNotFoundException_whenProjectDoesNotExist() {
        // Arrange
        CreateEnvironmentRequest request = new CreateEnvironmentRequest("dev", "Development");
        when(projectRepository.findByProjectKey("unknown")).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.createEnvironment("unknown", request)
        );
        assertEquals("Project not found with key: unknown", ex.getMessage());

        verify(projectRepository).findByProjectKey("unknown");
        verifyNoInteractions(environmentRepository);
    }

    @Test
    void createEnvironment_shouldThrowConflictException_whenEnvKeyAlreadyExists() {
        // Arrange
        CreateEnvironmentRequest request = new CreateEnvironmentRequest("prod", "Production");
        Project project = new Project("shop-app", "Shop App", Instant.parse("2026-12-29T13:48:45Z"));
        ReflectionTestUtils.setField(project, "id", 1L);

        when(projectRepository.findByProjectKey("shop-app")).thenReturn(Optional.of(project));
        when(environmentRepository.existsByProjectIdAndEnvKey(1L, "prod")).thenReturn(true);

        // Act & Assert
        ConflictException ex = assertThrows(
                ConflictException.class,
                () -> projectService.createEnvironment("shop-app", request)
        );
        assertEquals("Environment key already exists for project: prod", ex.getMessage());

        verify(projectRepository).findByProjectKey("shop-app");
        verify(environmentRepository).existsByProjectIdAndEnvKey(1L, "prod");
        verify(environmentRepository, never()).save(any(Environment.class));
    }

    // --- listEnvironments ---

    @Test
    void listEnvironments_shouldReturnMappedEnvironmentResponses() {
        // Arrange
        Project project = new Project("shop-app", "Shop App", Instant.parse("2026-12-29T13:48:45Z"));
        ReflectionTestUtils.setField(project, "id", 1L);

        Environment devEnv = new Environment("dev", "Development", project);
        ReflectionTestUtils.setField(devEnv, "id", 10L);

        Environment prodEnv = new Environment("prod", "Production", project);
        ReflectionTestUtils.setField(prodEnv, "id", 11L);

        when(projectRepository.findByProjectKey("shop-app")).thenReturn(Optional.of(project));
        when(environmentRepository.findAllByProjectId(1L)).thenReturn(List.of(devEnv, prodEnv));

        // Act
        List<EnvironmentResponse> responses = projectService.listEnvironments("shop-app");

        // Assert
        assertEquals(2, responses.size());

        assertEquals(10L, responses.get(0).id());
        assertEquals("dev", responses.get(0).envKey());
        assertEquals("Development", responses.get(0).name());
        assertEquals("shop-app", responses.get(0).projectKey());

        assertEquals(11L, responses.get(1).id());
        assertEquals("prod", responses.get(1).envKey());
        assertEquals("Production", responses.get(1).name());
        assertEquals("shop-app", responses.get(1).projectKey());

        verify(projectRepository).findByProjectKey("shop-app");
        verify(environmentRepository).findAllByProjectId(1L);
    }

    @Test
    void listEnvironments_shouldThrowResourceNotFoundException_whenProjectDoesNotExist() {
        // Arrange
        when(projectRepository.findByProjectKey("unknown")).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> projectService.listEnvironments("unknown")
        );
        assertEquals("Project not found with key: unknown", ex.getMessage());

        verify(projectRepository).findByProjectKey("unknown");
        verifyNoInteractions(environmentRepository);
    }
}
