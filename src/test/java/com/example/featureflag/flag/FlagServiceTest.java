package com.example.featureflag.flag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.featureflag.common.ConflictException;
import com.example.featureflag.common.ResourceNotFoundException;
import com.example.featureflag.project.Environment;
import com.example.featureflag.project.EnvironmentRepository;
import com.example.featureflag.project.Project;
import com.example.featureflag.project.ProjectRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class FlagServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private EnvironmentRepository environmentRepository;

    @Mock
    private FeatureFlagRepository featureFlagRepository;

    @Mock
    private FlagValueRepository flagValueRepository;

    @InjectMocks
    private FeatureFlagService flagService;

    @Test
    void createFeatureFlag_whenValidRequest_createsAndReturnsFlag() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        CreateFlagRequest request = new CreateFlagRequest("dark-mode", "Dark Mode", "Enable dark mode");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(featureFlagRepository.existsByProjectIdAndFlagKey(1L, "dark-mode")).thenReturn(false);
        when(featureFlagRepository.save(any(FeatureFlag.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        FlagResponse response = flagService.createFeatureFlag(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals("dark-mode", response.flagKey());
        assertEquals("Enable dark mode", response.description());
assertEquals(1L, response.projectId());
        assertNotNull(response.createdAt());
        verify(featureFlagRepository).save(any(FeatureFlag.class));
    }

    @Test
    void createFeatureFlag_whenDuplicateKey_throwsConflictException() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        CreateFlagRequest request = new CreateFlagRequest("dark-mode", "Dark Mode", "Enable dark mode");


        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(featureFlagRepository.existsByProjectIdAndFlagKey(1L, "dark-mode")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictException.class,
                () -> flagService.createFeatureFlag(1L, request));

        verify(featureFlagRepository, never()).save(any(FeatureFlag.class));
    }

    @Test
    void createFeatureFlag_whenProjectNotFound_throwsResourceNotFoundException() {
        // Arrange
        CreateFlagRequest request = new CreateFlagRequest("dark-mode", "Dark Mode",  "Enable dark mode");
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> flagService.createFeatureFlag(99L, request));

        verify(featureFlagRepository, never()).save(any(FeatureFlag.class));
    }

    @Test
    void getFeatureFlag_whenFlagNotFound_throwsResourceNotFoundException() {
        // Arrange
        when(featureFlagRepository.findByProjectIdAndFlagKey(1L, "unknown-flag"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> flagService.getFeatureFlag(1L, "unknown-flag"));
    }

    @Test
    void listFeatureFlags_whenProjectExists_returnsAllFlags() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        FeatureFlag flag1 = createFeatureFlag(10L, project, "dark-mode", "Dark UI");
        FeatureFlag flag2 = createFeatureFlag(11L, project, "new-checkout", "Checkout v2");

when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(featureFlagRepository.findAllByProjectId(1L)).thenReturn(List.of(flag1, flag2));

        // Act
        List<FlagResponse> result = flagService.listFeatureFlags(1L);

        // Assert
        assertEquals(2, result.size());
        assertEquals("dark-mode", result.get(0).flagKey());
        assertEquals("new-checkout", result.get(1).flagKey());
    }

    @Test
    void listFeatureFlags_whenProjectNotFound_throwsResourceNotFoundException() {
        // Arrange
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> flagService.listFeatureFlags(99L));

        verify(featureFlagRepository, never()).findAllByProjectId(any());
    }

    @Test
    void updateFlagValue_whenNoExistingValue_insertsNewFlagValue() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        FeatureFlag flag = createFeatureFlag(10L, project, "dark-mode", "Dark UI");
        Environment env = createEnvironment(20L, project, "prod");
        UpdateFlagValueRequest request = new UpdateFlagValueRequest(true);

        when(featureFlagRepository.findByProjectIdAndFlagKey(1L, "dark-mode"))
                .thenReturn(Optional.of(flag));
        when(environmentRepository.findByIdAndProjectId(20L, 1L))
                .thenReturn(Optional.of(env));
        when(flagValueRepository.findByFeatureFlagIdAndEnvironmentId(10L, 20L))
                .thenReturn(Optional.empty());
        when(flagValueRepository.save(any(FlagValue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        FlagValueResponse response = flagService.updateFlagValue(1L, "dark-mode", 20L, request);

       // Assert
   assertNotNull(response);
   assertEquals(10L, response.featureFlagId());
   assertEquals(20L, response.environmentId());
   assertTrue(response.enabled());
   assertNotNull(response.createdAt());
   verify(flagValueRepository).save(any(FlagValue.class));
    }

    @Test
    void updateFlagValue_whenExistingValueFound_updatesFlagValue() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        FeatureFlag flag = createFeatureFlag(10L, project, "dark-mode", "Dark UI");
        Environment env = createEnvironment(20L, project, "prod");
        Instant oldTimestamp = Instant.parse("2026-01-01T00:00:00Z");
        FlagValue existingValue = new FlagValue(flag, env, false, oldTimestamp);
        ReflectionTestUtils.setField(existingValue, "id", 100L);

        when(featureFlagRepository.findByProjectIdAndFlagKey(1L, "dark-mode"))
                .thenReturn(Optional.of(flag));
        when(environmentRepository.findByIdAndProjectId(20L, 1L))
                .thenReturn(Optional.of(env));
        when(flagValueRepository.findByFeatureFlagIdAndEnvironmentId(10L, 20L))
                .thenReturn(Optional.of(existingValue));
      
        // Act
        FlagValueResponse response = flagService.updateFlagValue(
                1L, "dark-mode", 20L, new UpdateFlagValueRequest(true));

        // Assert
assertEquals(100L, response.id());
assertEquals(10L, response.featureFlagId());
assertEquals(20L, response.environmentId());
assertTrue(response.enabled());
assertTrue(existingValue.isEnabled());

    }

    @Test
    void updateFlagValue_whenEnvironmentNotInProject_throwsResourceNotFoundException() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        FeatureFlag flag = createFeatureFlag(10L, project, "dark-mode", "Dark UI");

        when(featureFlagRepository.findByProjectIdAndFlagKey(1L, "dark-mode"))
                .thenReturn(Optional.of(flag));
        when(environmentRepository.findByIdAndProjectId(99L, 1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> flagService.updateFlagValue(1L, "dark-mode", 99L, new UpdateFlagValueRequest(true)));

        verify(flagValueRepository, never()).save(any(FlagValue.class));
    }

    @Test
    void listFlagValues_whenFlagExists_returnsAllValues() {
        // Arrange
        Project project = createProject(1L, "shop-backend");
        FeatureFlag flag = createFeatureFlag(10L, project, "dark-mode", "Dark UI");
        Environment dev = createEnvironment(20L, project, "dev");
        Environment prod = createEnvironment(21L, project, "prod");

        FlagValue devValue = new FlagValue(flag, dev, true, Instant.now());
        FlagValue prodValue = new FlagValue(flag, prod, false, Instant.now());

        when(featureFlagRepository.findByProjectIdAndFlagKey(1L, "dark-mode"))
                .thenReturn(Optional.of(flag));
        when(flagValueRepository.findAllByFeatureFlagId(10L))
                .thenReturn(List.of(devValue, prodValue));

        // Act
        List<FlagValueResponse> result = flagService.listFlagValues(1L, "dark-mode");
// Assert
assertEquals(2, result.size());
assertEquals(20L, result.get(0).environmentId());
assertTrue(result.get(0).enabled());
assertEquals(21L, result.get(1).environmentId());
assertEquals(false, result.get(1).enabled());

    }

    // --- Hilfsmethoden für Testdaten ---

    private Project createProject(Long id, String projectKey) {
        Project project = new Project(projectKey, "Test Project", Instant.now());
        ReflectionTestUtils.setField(project, "id", id);
        return project;
    }

    private Environment createEnvironment(Long id, Project project, String envKey) {
        Environment environment = new Environment(envKey,envKey.toUpperCase(), project);
        ReflectionTestUtils.setField(environment, "id", id);
        return environment;
    }

    private FeatureFlag createFeatureFlag(Long id, Project project, String flagKey, String description) {
        FeatureFlag flag = new FeatureFlag(flagKey,"Dark Mode", description, project, Instant.now());
        ReflectionTestUtils.setField(flag, "id", id);
        return flag;
    }
}
