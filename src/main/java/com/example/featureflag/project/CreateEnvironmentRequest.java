package com.example.featureflag.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEnvironmentRequest(
    @NotBlank
    @Size(max = 64)
    String envKey,
    @NotBlank
    @Size(max = 120)        
    String name
) {

}
