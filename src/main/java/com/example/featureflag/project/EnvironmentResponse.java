package com.example.featureflag.project;

public record EnvironmentResponse(
    Long id,
    String envKey,
    String name,
    String projectKey
) {

}
