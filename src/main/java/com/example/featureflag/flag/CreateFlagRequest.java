package com.example.featureflag.flag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFlagRequest(  
    @NotBlank
    @Size(max = 100)
    String flagKey,
    @NotBlank
    @Size(max = 150)
    String name,
    @Size(max = 500)
    String description
    ) {}


