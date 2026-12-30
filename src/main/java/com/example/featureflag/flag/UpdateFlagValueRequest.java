package com.example.featureflag.flag;

 
import jakarta.validation.constraints.NotNull;

public record UpdateFlagValueRequest(
    @NotNull    
    Boolean enabled
) {
 }
