package com.example.featureflag.evaluation;

import java.time.Instant;
import java.util.List;

public record BulkEvaluationResponse(
    String projectKey,
    String envKey,
    Instant evaluatedAt,
    List<EvaluationResponse> flags
) {

}
