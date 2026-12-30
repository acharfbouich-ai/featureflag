package com.example.featureflag.project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnvironmentRepository extends JpaRepository<Environment, Long> {

    
    boolean existsByProjectIdAndEnvKey(Long projectId, String envKey);

    List<Environment> findAllByProjectId(Long projectId);

    Optional<Environment> findByProjectIdAndEnvKey(Long projectId, String envKey);


    Optional<Environment> findByIdAndProjectId(Long id, Long projectId);


}
