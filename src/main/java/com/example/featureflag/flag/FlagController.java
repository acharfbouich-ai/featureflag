package com.example.featureflag.flag;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;



@RestController
@RequestMapping("/api/v1/projects/{projectId}/flags")
public class FlagController {

private final FeatureFlagService flagService;

    public FlagController(FeatureFlagService flagService) {
        this.flagService = flagService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public FlagResponse createFeatureFlag(@PathVariable Long projectId, @Valid@RequestBody CreateFlagRequest request) {
        return flagService.createFeatureFlag(projectId, request);
    }
    @GetMapping()
    public List<FlagResponse> listFeatureFlags(@PathVariable Long projectId) {
        return flagService.listFeatureFlags(projectId);
    }
    @PutMapping("/{flagKey}/values/{environmentId}")   
     public FlagValueResponse updateFlagValue(@PathVariable Long projectId, @PathVariable String flagKey , @PathVariable Long environmentId , @Valid @RequestBody UpdateFlagValueRequest request) {
        return flagService.updateFlagValue(projectId, flagKey, environmentId, request);
    }
    @GetMapping("/{flagKey}/values")
    public List<FlagValueResponse> listFlagValues(@PathVariable Long projectId, @PathVariable String flagKey) {
        return flagService.listFlagValues(projectId, flagKey);
    }
    @GetMapping("/{flagKey}")
    public FlagResponse getFeatureFlag(@PathVariable Long projectId, @PathVariable String flagKey) {
    return flagService.getFeatureFlag(projectId, flagKey);
}

}
