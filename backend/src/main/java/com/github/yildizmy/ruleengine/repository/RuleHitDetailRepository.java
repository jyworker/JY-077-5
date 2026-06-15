package com.github.yildizmy.ruleengine.repository;

import com.github.yildizmy.ruleengine.domain.entity.RuleHitDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Repository
public interface RuleHitDetailRepository extends JpaRepository<RuleHitDetail, Long> {

    List<RuleHitDetail> findByUserIdOrderByHitTimeDesc(Long userId);

    Page<RuleHitDetail> findByUserId(Long userId, Pageable pageable);

    Page<RuleHitDetail> findByRuleId(Long ruleId, Pageable pageable);

    @Query("SELECT COUNT(h) FROM RuleHitDetail h WHERE h.userId = :userId AND h.ruleId = :ruleId AND h.hitTime >= :startTime")
    Long countByUserIdAndRuleIdAndHitTimeAfter(
            @Param("userId") Long userId,
            @Param("ruleId") Long ruleId,
            @Param("startTime") Instant startTime
    );

    @Query("SELECT COALESCE(SUM(h.transactionAmount), 0) FROM RuleHitDetail h " +
            "WHERE h.userId = :userId AND h.ruleId = :ruleId AND h.hitTime >= :startTime")
    BigDecimal sumAmountByUserIdAndRuleIdAndHitTimeAfter(
            @Param("userId") Long userId,
            @Param("ruleId") Long ruleId,
            @Param("startTime") Instant startTime
    );

    @Query("SELECT h FROM RuleHitDetail h WHERE h.userId = :userId AND h.hitTime BETWEEN :startTime AND :endTime ORDER BY h.hitTime ASC")
    List<RuleHitDetail> findByUserIdAndHitTimeBetween(
            @Param("userId") Long userId,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );
}
