package com.github.yildizmy.ruleengine.repository;

import com.github.yildizmy.ruleengine.domain.entity.RuleConflictLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface RuleConflictLogRepository extends JpaRepository<RuleConflictLog, Long> {

    Page<RuleConflictLog> findByRule1IdOrRule2IdOrderByCreatedAtDesc(Long rule1Id, Long rule2Id, Pageable pageable);

    Page<RuleConflictLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT c FROM RuleConflictLog c WHERE c.createdAt BETWEEN :startTime AND :endTime ORDER BY c.createdAt ASC")
    List<RuleConflictLog> findByCreatedAtBetween(
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );
}
