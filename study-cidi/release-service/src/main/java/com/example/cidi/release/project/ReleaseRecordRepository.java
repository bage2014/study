package com.example.cidi.release.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReleaseRecordRepository extends JpaRepository<ReleaseRecord, Long> {

    List<ReleaseRecord> findByProjectIdOrderByIdDesc(Long projectId);

    void deleteByProjectId(Long projectId);
}
