package com.study.wsm.repository;

import com.study.wsm.entity.MemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<MemberEntity, Long> {

    Optional<MemberEntity> findByName(String name);

    List<MemberEntity> findAllByOrderByNameAsc();
}
