package com.github.yildizmy.ruleengine.repository;

import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.enums.RuleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LimitRuleRepository extends JpaRepository<LimitRule, Long> {

    Optional<LimitRule> findByRuleName(String ruleName);

    List<LimitRule> findByIsActiveTrueAndStatus(RuleStatus status);

    Page<LimitRule> findByIsActiveTrueAndStatus(RuleStatus status, Pageable pageable);

    @Query("SELECT r FROM LimitRule r WHERE r.isActive = true AND r.status = 'ACTIVE' " +
            "AND r.effectiveFrom <= :now AND (r.effectiveTo IS NULL OR r.effectiveTo > :now) " +
            "ORDER BY r.priority DESC, r.id ASC")
    List<LimitRule> findAllActiveEffectiveRules(@Param("now") java.time.Instant now);

    @Query("SELECT r FROM LimitRule r WHERE r.isActive = true AND r.status = 'ACTIVE' " +
            "AND r.effectiveFrom <= :now AND (r.effectiveTo IS NULL OR r.effectiveTo > :now) " +
            "AND (r.userLevel IS NULL OR r.userLevel = :userLevel) " +
            "AND (r.roleType IS NULL OR r.roleType = :roleType) " +
            "AND (r.transactionType.id IS NULL OR r.transactionType.id = :transactionTypeId) " +
            "ORDER BY r.priority DESC, r.id ASC")
    List<LimitRule> findMatchingRules(
            @Param("userLevel") com.github.yildizmy.ruleengine.domain.enums.UserLevel userLevel,
            @Param("roleType") String roleType,
            @Param("transactionTypeId") Long transactionTypeId,
            @Param("now") java.time.Instant now
    );

    boolean existsByRuleName(String ruleName);
}
