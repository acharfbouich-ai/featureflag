package com.example.featureflag.project;
import java.time.Instant;

public record ProjectResponse(

    Long id,
    String projectKey,
    String name,
    Instant createdAt
) {

    
}
