package com.example.cidi.release.project;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReleaseProjectRepository extends JpaRepository<ReleaseProject, Long> {

    boolean existsByGitlabConfigId(Long gitlabConfigId);

    boolean existsByRegistryConfigId(Long registryConfigId);

    boolean existsByName(String name);

    boolean existsByEdgePort(Integer edgePort);

    boolean existsByEdgePortAndIdNot(Integer edgePort, Long id);
}
