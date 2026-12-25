package com.study.wsm.repository;

import com.study.wsm.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<ProjectEntity, Long> {

    Optional<ProjectEntity> findByCode(String code);

    List<ProjectEntity> findAllByOrderByCodeAsc();
}
