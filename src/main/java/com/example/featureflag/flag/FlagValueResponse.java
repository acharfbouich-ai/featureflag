package com.example.featureflag.flag;

import java.time.Instant;

public record FlagValueResponse(
    Long id,
    Long featureFlagId,
    Long environmentId,
    Instant createdAt,
    Boolean enabled
) {

}
