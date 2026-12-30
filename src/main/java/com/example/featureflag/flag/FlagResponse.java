package com.example.featureflag.flag;

import java.time.Instant;

public record FlagResponse(
    Long id,
    String flagKey,
    String name,
    String description,
    Long projectId,
    Instant createdAt
) {

}
