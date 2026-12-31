package com.example.featureflag.evaluation;

import java.time.Instant;

public record EvaluationResponse(
    String flagKey,
    boolean enabled,
    EvaluationReason reason,
    Instant evaluatedAt
) {

}
