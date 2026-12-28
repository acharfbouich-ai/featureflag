package com.example.featureflag.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest( 
    @NotBlank
    @Size(max = 64)
    String projectKey, 
    @NotBlank
    @Size(max = 120)
    String name) { }


