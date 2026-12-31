package com.example.featureflag.flag;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FlagValueRepository extends JpaRepository<FlagValue, Long> {
       Optional<FlagValue> findByFeatureFlagIdAndEnvironmentId(Long featureFlagId, Long environmentId);

       List<FlagValue> findAllByFeatureFlagId(Long featureFlagId);


       boolean existsByFeatureFlagIdAndEnvironmentId(Long featureFlagId, Long environmentId);

       List<FlagValue> findAllByEnvironmentId(Long environmentId);

}
