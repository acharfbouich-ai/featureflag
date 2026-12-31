package com.example.featureflag.evaluation;

import org.springframework.stereotype.Service;

import com.example.featureflag.flag.FeatureFlagRepository;
import com.example.featureflag.flag.FlagValueRepository;
import com.example.featureflag.project.EnvironmentRepository;
import com.example.featureflag.project.ProjectRepository;

@Service
public class EvaluationService {

    private final ProjectRepository projectrepository;
    private final EnvironmentRepository environmentRepository;
    private final FlagValueRepository flagValueRepository;
    private final FeatureFlagRepository featureFlagRepository;

    public EvaluationService(ProjectRepository projectrepository, EnvironmentRepository environmentRepository, FlagValueRepository flagValueRepository, FeatureFlagRepository featureFlagRepository) {
        this.projectrepository = projectrepository;
        this.environmentRepository = environmentRepository;
        this.flagValueRepository = flagValueRepository;
        this.featureFlagRepository = featureFlagRepository;
    }

    

}
