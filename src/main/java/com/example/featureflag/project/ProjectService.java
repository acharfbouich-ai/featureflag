package com.example.featureflag.project;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.featureflag.common.ConflictException;
import com.example.featureflag.common.ResourceNotFoundException;

import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

     private final ProjectRepository projectRepository ;
     private final EnvironmentRepository environmentRepository;

     public ProjectService(ProjectRepository projectRepository, EnvironmentRepository environmentRepository) {
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
    }
    
    private Project findProjectorThrow(String projectKey) {
        return projectRepository.findByProjectKey(projectKey)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with key: " + projectKey));
    }
    private ProjectResponse toProjectResponse(Project project) {
        return new ProjectResponse(project.getId(), project.getProjectKey(), project.getName() ,  project.getCreatedAt());
    }
    private EnvironmentResponse toEnvironmentResponse(Environment environment) {
        return new EnvironmentResponse(environment.getId(), environment.getEnvKey(), environment.getName(), environment.getProject().getProjectKey());
    }

    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (projectRepository.existsByProjectKey(request.projectKey())) {
            throw new ConflictException("Project key already exists: " + request.projectKey());
        }
        Project project = new Project(request.projectKey(), request.name(), Instant.now());
        Project savedProject = projectRepository.save(project);
        return toProjectResponse(savedProject);
    }
    @Transactional(readOnly = true)
    public ProjectResponse getProject(String projectKey) {
        Project project = findProjectorThrow(projectKey);
        return toProjectResponse(project);
    }

    @Transactional(readOnly = true)
    public  List<ProjectResponse> listProjects() {
        List<Project> projects = projectRepository.findAll();
        return projects.stream()
                .map(this::toProjectResponse)
                .toList();
    }

    @Transactional
    public EnvironmentResponse createEnvironment(String projectKey, CreateEnvironmentRequest request) {
        Project project = findProjectorThrow(projectKey);
        if (environmentRepository.existsByProjectIdAndEnvKey(project.getId(), request.envKey())) {
            throw new ConflictException("Environment key already exists for project: " + request.envKey());
        }
        Environment environment = new Environment(request.envKey(), request.name(), project);
        Environment savedEnvironment = environmentRepository.save(environment);
        return toEnvironmentResponse(savedEnvironment);
    }

    @Transactional(readOnly = true)
    public List<EnvironmentResponse> listEnvironments(String projectKey) {
        Project project = findProjectorThrow(projectKey);
        List<Environment> environments = environmentRepository.findAllByProjectId(project.getId());
        return environments.stream()
                .map(this::toEnvironmentResponse)
                .toList();
    }
    
    
}
