package com.example.cidi.release.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ReleaseTaskRepository extends JpaRepository<ReleaseTask, Long> {

    List<ReleaseTask> findTop50ByProjectIdOrderByIdDesc(Long projectId);

    List<ReleaseTask> findTop50ByOrderByIdDesc();

    boolean existsByProjectIdAndStatusIn(Long projectId, Collection<TaskStatus> statuses);

    void deleteByProjectId(Long projectId);
}
