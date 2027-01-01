package com.example.featureflag.flag;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.example.featureflag.project.Environment;
import org.springframework.stereotype.Service;

import com.example.featureflag.common.ConflictException;
import com.example.featureflag.common.ResourceNotFoundException;
import com.example.featureflag.project.EnvironmentRepository;
import com.example.featureflag.project.Project;
import com.example.featureflag.project.ProjectRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class FeatureFlagService {
   
     private final FeatureFlagRepository featureFlagRepository;
     private final FlagValueRepository flagValueRepository;
     private final ProjectRepository projectRepository;
     private final EnvironmentRepository environmentRepository;


    public FeatureFlagService(FeatureFlagRepository featureFlagRepository, FlagValueRepository flagValueRepository, ProjectRepository projectRepository, EnvironmentRepository environmentRepository) {
        this.featureFlagRepository = featureFlagRepository;
        this.flagValueRepository = flagValueRepository;
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
}
private FlagResponse toFlagResponse(FeatureFlag featureFlag) {
        return new FlagResponse(
                featureFlag.getId(),
                featureFlag.getFlagKey(),
                featureFlag.getName(),
                featureFlag.getDescription(),
                featureFlag.getProject().getId(),
                featureFlag.getCreatedAt()
        );
    }
        private FlagValueResponse toFlagValueResponse(FlagValue flagValue) {
        return new FlagValueResponse(
                flagValue.getId(),
                flagValue.getFeatureFlag().getId(),
                flagValue.getEnvironment().getId(),
                flagValue.getUpdatedAt(),
                flagValue.isEnabled()
        );
    }
    @Transactional
    public FlagResponse createFeatureFlag(Long projectId, CreateFlagRequest request) {
        // Check if the project exists
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Check if the flag key already exists for the project
        if (featureFlagRepository.existsByProjectIdAndFlagKey(projectId, request.flagKey())) {
            throw new ConflictException("Feature flag with the same key already exists for this project");
        }

        // Create and save the new feature flag
        FeatureFlag featureFlag = new FeatureFlag(request.flagKey(), request.name(), request.description(), project, Instant.now());
       
         featureFlag = featureFlagRepository.save(featureFlag);

        return toFlagResponse(featureFlag);
    }
    @Transactional(readOnly = true)
    public FlagResponse getFeatureFlag(Long projectId, String flagKey) {
       FeatureFlag featureFlag = featureFlagRepository
        .findByProjectIdAndFlagKey(projectId, flagKey)
        .orElseThrow(() -> new ResourceNotFoundException(
                "Feature flag not found for projectId=" + projectId + ", flagKey=" + flagKey));

        return toFlagResponse(featureFlag);
    }
    @Transactional(readOnly = true)
    public List<FlagResponse> listFeatureFlags(Long projectId) {
        // Check if the project exists
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        // Retrieve all feature flags for the project
        List<FeatureFlag> featureFlags = featureFlagRepository.findAllByProjectId(project.getId());

        // Convert to FlagResponse DTOs
        return featureFlags.stream()
                .map(this::toFlagResponse)
                .toList();
    }

   @Transactional
   public FlagValueResponse updateFlagValue(
        Long projectId,
        String flagKey,
        Long environmentId,
        UpdateFlagValueRequest request) {

    FeatureFlag featureFlag = featureFlagRepository
            .findByProjectIdAndFlagKey(projectId, flagKey)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Feature flag not found for projectId=" + projectId + ", flagKey=" + flagKey));

    Environment environment = environmentRepository
            .findByIdAndProjectId(environmentId, projectId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Environment not found for projectId=" + projectId + ", environmentId=" + environmentId));

    Instant now = Instant.now();
    Optional<FlagValue> existingFlagValue = flagValueRepository
            .findByFeatureFlagIdAndEnvironmentId(featureFlag.getId(), environment.getId());

    FlagValue flagValue;
    if (existingFlagValue.isPresent()) {
        flagValue = existingFlagValue.get();
        // Methodennamen ggf. an deine Änderungsmethode in FlagValue.java anpassen

        flagValue.updateEnabled(request.enabled(), now);
    } else {
        flagValue = flagValueRepository.save(
                new FlagValue(featureFlag, environment, request.enabled(), now));
    }

    return toFlagValueResponse(flagValue);
}

@Transactional(readOnly = true)
 public List<FlagValueResponse> listFlagValues(Long projectId, String flagKey) {
    FeatureFlag featureFlag = featureFlagRepository
            .findByProjectIdAndFlagKey(projectId, flagKey)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Feature flag not found for projectId=" + projectId + ", flagKey=" + flagKey));

    List<FlagValue> flagValues = flagValueRepository.findAllByFeatureFlagId(featureFlag.getId());

    return flagValues.stream()
            .map(this::toFlagValueResponse)
            .toList();
}
           

        
}