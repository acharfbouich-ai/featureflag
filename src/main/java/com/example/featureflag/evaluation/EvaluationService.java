package com.example.featureflag.evaluation;


import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import java.util.List;
import org.springframework.stereotype.Service;

import com.example.featureflag.common.ResourceNotFoundException;
import com.example.featureflag.flag.FeatureFlag;
import com.example.featureflag.flag.FeatureFlagRepository;
import com.example.featureflag.flag.FlagValue;
import com.example.featureflag.flag.FlagValueRepository;
import com.example.featureflag.project.EnvironmentRepository;
import com.example.featureflag.project.Project;
import com.example.featureflag.project.ProjectRepository;
import com.example.featureflag.project.Environment;

import org.springframework.transaction.annotation.Transactional;

@Service
public class EvaluationService {

    private final ProjectRepository projectRepository;
    private final EnvironmentRepository environmentRepository;
    private final FlagValueRepository flagValueRepository;
    private final FeatureFlagRepository featureFlagRepository;

    public EvaluationService(ProjectRepository projectRepository, EnvironmentRepository environmentRepository, FlagValueRepository flagValueRepository, FeatureFlagRepository featureFlagRepository) {
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
        this.flagValueRepository = flagValueRepository;
        this.featureFlagRepository = featureFlagRepository;
    }
    private EvaluationResponse toEvaluationResponse(
        FeatureFlag featureFlag,
        FlagValue flagValue,
        Instant evaluatedAt) {

    boolean valueFound = flagValue != null;

    boolean enabled = valueFound
            && Boolean.TRUE.equals(flagValue.isEnabled());

    EvaluationReason reason = valueFound
            ? EvaluationReason.FLAG_VALUE_FOUND
            : EvaluationReason.DEFAULT_FALLBACK;

    return new EvaluationResponse(
            featureFlag.getFlagKey(),
            enabled,
            reason,
            evaluatedAt);
}

    @Transactional(readOnly = true)
    public EvaluationResponse evaluateFlag(String projectKey, String envKey, String flagKey){
            Project project =  projectRepository.findByProjectKey(projectKey)
                 .orElseThrow(() -> new ResourceNotFoundException("Project not found with key: " +  projectKey));
            Environment environment = environmentRepository.findByProjectIdAndEnvKey(project.getId(), envKey)
                 .orElseThrow(() -> new ResourceNotFoundException("Environment not found with key: " +  envKey));
            FeatureFlag featureFlag = featureFlagRepository.findByProjectIdAndFlagKey(project.getId(), flagKey)
                 .orElseThrow(() -> new ResourceNotFoundException("Feature flag not found with key: " +  flagKey));
            Optional<FlagValue> flagValue = flagValueRepository.findByFeatureFlagIdAndEnvironmentId(featureFlag.getId(), environment.getId());
            
            if(flagValue.isPresent() ){
                return new EvaluationResponse(featureFlag.getFlagKey(), flagValue.get().isEnabled() ,EvaluationReason.FLAG_VALUE_FOUND,Instant.now());
            }else{
                return new EvaluationResponse(featureFlag.getFlagKey(), false, EvaluationReason.DEFAULT_FALLBACK, Instant.now());
            }
        }
   @Transactional(readOnly = true)
public BulkEvaluationResponse evaluateFlags(String projectKey, String envKey) {
    Project project = projectRepository.findByProjectKey(projectKey)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Project nicht gefunden mit key: " + projectKey));

    Environment environment = environmentRepository
            .findByProjectIdAndEnvKey(project.getId(), envKey)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Environment nicht gefunden mit key: " + envKey));

    List<FeatureFlag> featureFlags =
            featureFlagRepository.findAllByProjectId(project.getId());

    List<FlagValue> flagValues =
            flagValueRepository.findAllByEnvironmentId(environment.getId());

    Map<Long, FlagValue> flagValuesByFeatureFlagId = flagValues.stream()
            .collect(Collectors.toMap(
                    flagValue -> flagValue.getFeatureFlag().getId(),
                    flagValue -> flagValue));

    Instant evaluatedAt = Instant.now();

    List<EvaluationResponse> evaluations = featureFlags.stream()
            .map(featureFlag -> toEvaluationResponse(
                    featureFlag,
                    flagValuesByFeatureFlagId.get(featureFlag.getId()),
                    evaluatedAt))
            .toList();

    return new BulkEvaluationResponse(
            projectKey,
            envKey,
            evaluatedAt,
            evaluations);
}
}