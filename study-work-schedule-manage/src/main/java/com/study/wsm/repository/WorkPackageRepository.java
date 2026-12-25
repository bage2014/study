package com.study.wsm.repository;

import com.study.wsm.entity.WorkPackageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkPackageRepository extends JpaRepository<WorkPackageEntity, Long> {

    Optional<WorkPackageEntity> findByExternalId(String externalId);

    List<WorkPackageEntity> findByProjectCode(String projectCode);

    List<WorkPackageEntity> findByAssignee(String assignee);
}
