package com.example.featureflag.project;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request) {
        
        return projectService.createProject(request);
    }

    @GetMapping()
    public List<ProjectResponse> listProjects() {
        return projectService.listProjects();
    }

    @GetMapping("/{projectKey}")
     public ProjectResponse getProject(@PathVariable String projectKey) {
        return projectService.getProject(projectKey);
    }
    @PostMapping("/{projectKey}/environments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnvironmentResponse createEnvironment(@PathVariable String projectKey, @Valid @RequestBody CreateEnvironmentRequest request) {
        
        return projectService.createEnvironment(projectKey, request);
    }
    
    @GetMapping("/{projectKey}/environments")
    public List<EnvironmentResponse> listEnvironments(@PathVariable String projectKey) {
        return projectService.listEnvironments(projectKey);
    }
    

}
