 package com.example.featureflag.evaluation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.featureflag.common.ResourceNotFoundException;
import com.example.featureflag.flag.FeatureFlag;
import com.example.featureflag.flag.FeatureFlagRepository;
import com.example.featureflag.flag.FlagValue;
import com.example.featureflag.flag.FlagValueRepository;
import com.example.featureflag.project.Environment;
import com.example.featureflag.project.EnvironmentRepository;
import com.example.featureflag.project.Project;
import com.example.featureflag.project.ProjectRepository;

class EvaluationServiceTest {

    private ProjectRepository projectRepository;
    private EnvironmentRepository environmentRepository;
    private FlagValueRepository flagValueRepository;
    private FeatureFlagRepository featureFlagRepository;

    private EvaluationService evaluationService;

    private Project project;
    private Environment environment;
    private FeatureFlag featureFlag;

    @BeforeEach
    void setUp() {
        projectRepository = mock(ProjectRepository.class);
        environmentRepository = mock(EnvironmentRepository.class);
        flagValueRepository = mock(FlagValueRepository.class);
        featureFlagRepository = mock(FeatureFlagRepository.class);

        evaluationService = new EvaluationService(
                projectRepository,
                environmentRepository,
                flagValueRepository,
                featureFlagRepository);

        project = mock(Project.class);
        environment = mock(Environment.class);
        featureFlag = mock(FeatureFlag.class);

        when(project.getId()).thenReturn(10L);
        when(environment.getId()).thenReturn(20L);
        when(featureFlag.getId()).thenReturn(30L);
        when(featureFlag.getFlagKey()).thenReturn("new-checkout");

        when(projectRepository.findByProjectKey("shop"))
                .thenReturn(Optional.of(project));

        when(environmentRepository.findByProjectIdAndEnvKey(10L, "test"))
                .thenReturn(Optional.of(environment));

        when(featureFlagRepository.findByProjectIdAndFlagKey(10L, "new-checkout"))
                .thenReturn(Optional.of(featureFlag));
    }

    @Test
    void evaluateFlagReturnsEnabledValueWhenStoredValueIsTrue() {
        FlagValue flagValue = mock(FlagValue.class);
        when(flagValue.isEnabled()).thenReturn(true);
        when(flagValueRepository.findByFeatureFlagIdAndEnvironmentId(30L, 20L))
                .thenReturn(Optional.of(flagValue));

        EvaluationResponse response =
                evaluationService.evaluateFlag("shop", "test", "new-checkout");

        assertEquals("new-checkout", response.flagKey());
        assertEquals(true, response.enabled());
        assertEquals(EvaluationReason.FLAG_VALUE_FOUND, response.reason());
        assertNotNull(response.evaluatedAt());
    }

    @Test
    void evaluateFlagReturnsDisabledValueWhenStoredValueIsFalse() {
        FlagValue flagValue = mock(FlagValue.class);
        when(flagValue.isEnabled()).thenReturn(false);
        when(flagValueRepository.findByFeatureFlagIdAndEnvironmentId(30L, 20L))
                .thenReturn(Optional.of(flagValue));

        EvaluationResponse response =
                evaluationService.evaluateFlag("shop", "test", "new-checkout");

        assertEquals(false, response.enabled());
        assertEquals(EvaluationReason.FLAG_VALUE_FOUND, response.reason());
    }

    @Test
    void evaluateFlagUsesDisabledFallbackWhenNoValueExists() {
        when(flagValueRepository.findByFeatureFlagIdAndEnvironmentId(30L, 20L))
                .thenReturn(Optional.empty());

        EvaluationResponse response =
                evaluationService.evaluateFlag("shop", "test", "new-checkout");

        assertEquals(false, response.enabled());
        assertEquals(EvaluationReason.DEFAULT_FALLBACK, response.reason());
    }

    @Test
    void evaluateFlagThrowsWhenProjectDoesNotExist() {
        when(projectRepository.findByProjectKey("shop"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> evaluationService.evaluateFlag("shop", "test", "new-checkout"));
        // Wenn das Projekt fehlt, dürfen die nachfolgenden Repositories nicht aufgerufen werden.
        verifyNoInteractions(environmentRepository, featureFlagRepository, flagValueRepository);
    }

    @Test
    void evaluateFlagThrowsWhenEnvironmentDoesNotExist() {
        when(environmentRepository.findByProjectIdAndEnvKey(10L, "test"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> evaluationService.evaluateFlag("shop", "test", "new-checkout"));

        verifyNoInteractions(featureFlagRepository, flagValueRepository);
    }

    @Test
    void evaluateFlagThrowsWhenFeatureFlagDoesNotExist() {
        when(featureFlagRepository.findByProjectIdAndFlagKey(10L, "new-checkout"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> evaluationService.evaluateFlag("shop", "test", "new-checkout"));

        verifyNoInteractions(flagValueRepository);
    }
      
@Test
void evaluateFlagsReturnsStoredAndFallbackValuesForAllProjectFlags() {
    FeatureFlag flagWithoutValue = mock(FeatureFlag.class);
    when(flagWithoutValue.getId()).thenReturn(31L);
    when(flagWithoutValue.getFlagKey()).thenReturn("old-checkout");

    when(featureFlagRepository.findAllByProjectId(10L))
            .thenReturn(List.of(featureFlag, flagWithoutValue));

    FlagValue storedValue = mock(FlagValue.class);
    when(storedValue.getFeatureFlag()).thenReturn(featureFlag);
    when(storedValue.isEnabled()).thenReturn(true);

    when(flagValueRepository.findAllByEnvironmentId(20L))
            .thenReturn(List.of(storedValue));

    BulkEvaluationResponse response =
            evaluationService.evaluateFlags("shop", "test");

    assertEquals("shop", response.projectKey());
    assertEquals("test", response.envKey());
    assertEquals(2, response.flags().size());

    EvaluationResponse found = response.flags().get(0);
    assertEquals("new-checkout", found.flagKey());
    assertEquals(true, found.enabled());
    assertEquals(EvaluationReason.FLAG_VALUE_FOUND, found.reason());

    EvaluationResponse fallback = response.flags().get(1);
    assertEquals("old-checkout", fallback.flagKey());
    assertEquals(false, fallback.enabled());
    assertEquals(EvaluationReason.DEFAULT_FALLBACK, fallback.reason());

    assertEquals(response.evaluatedAt(), found.evaluatedAt());
    assertEquals(response.evaluatedAt(), fallback.evaluatedAt());
}

@Test
void evaluateFlagsReturnsStoredFalseValueAsFound() {
    when(featureFlagRepository.findAllByProjectId(10L))
            .thenReturn(List.of(featureFlag));

    FlagValue storedValue = mock(FlagValue.class);
    when(storedValue.getFeatureFlag()).thenReturn(featureFlag);
    when(storedValue.isEnabled()).thenReturn(false);

    when(flagValueRepository.findAllByEnvironmentId(20L))
            .thenReturn(List.of(storedValue));

    BulkEvaluationResponse response =
            evaluationService.evaluateFlags("shop", "test");

    assertEquals(1, response.flags().size());
    assertEquals(false, response.flags().get(0).enabled());
    assertEquals(EvaluationReason.FLAG_VALUE_FOUND, response.flags().get(0).reason());
}

@Test
void evaluateFlagsReturnsEmptyListWhenProjectHasNoFlags() {
    when(featureFlagRepository.findAllByProjectId(10L))
            .thenReturn(List.of());
    when(flagValueRepository.findAllByEnvironmentId(20L))
            .thenReturn(List.of());

    BulkEvaluationResponse response =
            evaluationService.evaluateFlags("shop", "test");

    assertEquals(0, response.flags().size());
}

@Test
void evaluateFlagsThrowsWhenProjectDoesNotExist() {
    when(projectRepository.findByProjectKey("shop"))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> evaluationService.evaluateFlags("shop", "test"));

    verifyNoInteractions(environmentRepository, featureFlagRepository, flagValueRepository);
}

@Test
void evaluateFlagsThrowsWhenEnvironmentDoesNotExist() {
    when(environmentRepository.findByProjectIdAndEnvKey(10L, "test"))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> evaluationService.evaluateFlags("shop", "test"));

    verifyNoInteractions(featureFlagRepository, flagValueRepository);
}
}

  