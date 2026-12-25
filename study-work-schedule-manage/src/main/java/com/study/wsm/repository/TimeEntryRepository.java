package com.study.wsm.repository;

import com.study.wsm.entity.TimeEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeEntryRepository extends JpaRepository<TimeEntryEntity, Long> {

    Optional<TimeEntryEntity> findByExternalId(String externalId);

    List<TimeEntryEntity> findByProjectCode(String projectCode);

    List<TimeEntryEntity> findByWorkDateBetween(LocalDate start, LocalDate end);

    List<TimeEntryEntity> findByMemberNameAndWorkDateBetween(String memberName, LocalDate start, LocalDate end);
}
