package com.example.featureflag.evaluation;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/api/v1/projects/{projectKey}/environments/{envKey}/flags")
public class EvaluationController {
   private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }
    @GetMapping("/{flagKey}/evaluation")
    public EvaluationResponse evaluateFlag(@PathVariable String projectKey, @PathVariable String flagKey, @PathVariable String envKey) {
        return evaluationService.evaluateFlag(projectKey, envKey, flagKey);
    }
    @GetMapping("/evaluation")
    public BulkEvaluationResponse evaluateFlags(@PathVariable String projectKey, @PathVariable String envKey) {
        return evaluationService.evaluateFlags(projectKey, envKey);
    }
}


