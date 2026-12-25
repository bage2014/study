package com.example.cidi.release.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReleaseEnvRepository extends JpaRepository<ReleaseEnv, Long> {

    Optional<ReleaseEnv> findByProjectId(Long projectId);

    void deleteByProjectId(Long projectId);
}
