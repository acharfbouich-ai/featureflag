package com.example.featureflag.flag;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {

    List<FeatureFlag> findAllByProjectId(Long projectId);

    Optional<FeatureFlag> findByProjectIdAndFlagKey(Long projectId, String flagKey);


    boolean existsByProjectIdAndFlagKey(Long projectId, String flagKey);

}
