package com.github.yildizmy.ruleengine.service;

import com.github.yildizmy.config.MessageSourceConfig;
import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.entity.RuleHitDetail;
import com.github.yildizmy.ruleengine.domain.enums.LimitType;
import com.github.yildizmy.ruleengine.domain.enums.UserLevel;
import com.github.yildizmy.ruleengine.dto.request.LimitCheckRequest;
import com.github.yildizmy.ruleengine.exception.LimitRuleViolationException;
import com.github.yildizmy.ruleengine.repository.LimitRuleRepository;
import com.github.yildizmy.ruleengine.repository.RuleHitDetailRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LimitCheckEngineService {

    private final MessageSourceConfig messageConfig;
    private final RuleCacheManager ruleCacheManager;
    private final RuleConflictResolver conflictResolver;
    private final RuleHitDetailRepository ruleHitDetailRepository;
    private final LimitRuleRepository limitRuleRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void checkLimits(LimitCheckRequest request) {
        List<LimitRule> candidateRules = findCandidateRules(request);
        if (candidateRules.isEmpty()) {
            log.debug("No limit rules matched for user: {}", request.getUserId());
            return;
        }

        List<LimitRule> resolvedRules = resolveConflicts(candidateRules);

        for (LimitRule rule : resolvedRules) {
            checkRule(rule, request);
        }
    }

    private List<LimitRule> findCandidateRules(LimitCheckRequest request) {
        UserLevel userLevel = parseUserLevel(request.getUserLevel());
        List<LimitRule> allRules = ruleCacheManager.getActiveRules();
        List<LimitRule> matched = new ArrayList<>();

        for (LimitRule rule : allRules) {
            if (matchesRule(rule, userLevel, request.getRoleType(), request.getTransactionTypeId())) {
                matched.add(rule);
            }
        }
        return matched;
    }

    private boolean matchesRule(LimitRule rule, UserLevel userLevel, String roleType, Long transactionTypeId) {
        if (rule.getUserLevel() != null) {
            if (userLevel == null || userLevel.getRank() < rule.getUserLevel().getRank()) {
                return false;
            }
        }

        if (rule.getRoleType() != null && !rule.getRoleType().isEmpty()) {
            if (roleType == null || !roleType.contains(rule.getRoleType())) {
                return false;
            }
        }

        if (rule.getTransactionType() != null) {
            if (transactionTypeId == null || !rule.getTransactionType().getId().equals(transactionTypeId)) {
                return false;
            }
        }

        return true;
    }

    private List<LimitRule> resolveConflicts(List<LimitRule> rules) {
        if (rules.size() <= 1) {
            return rules;
        }

        List<LimitRule> resolved = new ArrayList<>();
        List<LimitRule> remaining = new ArrayList<>(rules);

        while (!remaining.isEmpty()) {
            LimitRule current = remaining.remove(0);
            LimitRule winner = current;

            for (int i = remaining.size() - 1; i >= 0; i--) {
                LimitRule other = remaining.get(i);
                var checkResult = conflictResolver.checkForConflicts(winner, List.of(other));
                if (checkResult.isHasConflict()) {
                    winner = conflictResolver.resolveBySpecificity(winner, other);
                    conflictResolver.logConflict(current, other,
                            checkResult.getConflictType(), checkResult.getConflictReason(), winner);
                    remaining.remove(i);
                }
            }
            resolved.add(winner);
        }

        return resolved;
    }

    private void checkRule(LimitRule rule, LimitCheckRequest request) {
        Instant startTime = Instant.now().minus(rule.getTimeWindow().getDuration());
        BigDecimal currentUsed;

        if (rule.getLimitType() == LimitType.COUNT) {
            Long count = ruleHitDetailRepository.countByUserIdAndRuleIdAndHitTimeAfter(
                    request.getUserId(), rule.getId(), startTime);
            currentUsed = BigDecimal.valueOf(count);
        } else {
            currentUsed = ruleHitDetailRepository.sumAmountByUserIdAndRuleIdAndHitTimeAfter(
                    request.getUserId(), rule.getId(), startTime);
        }

        BigDecimal projectedUsed = currentUsed.add(
                rule.getLimitType() == LimitType.COUNT ? BigDecimal.ONE : request.getAmount()
        );

        if (projectedUsed.compareTo(rule.getLimitValue()) > 0) {
            String errorMessage = messageConfig.getMessage(rule.getErrorCode());
            log.warn("Limit rule violated: rule={}, user={}, currentUsed={}, requested={}, limit={}",
                    rule.getRuleName(), request.getUserId(), currentUsed, request.getAmount(), rule.getLimitValue());

            saveHitDetail(rule, request, true, rule.getErrorCode(), null);

            throw new LimitRuleViolationException(
                    errorMessage,
                    rule.getErrorCode(),
                    rule.getId(),
                    rule.getRuleName()
            );
        }
    }

    @Transactional
    public void recordSuccess(LimitCheckRequest request, Long transactionId) {
        List<LimitRule> candidateRules = findCandidateRules(request);
        List<LimitRule> resolvedRules = resolveConflicts(candidateRules);

        for (LimitRule rule : resolvedRules) {
            saveHitDetail(rule, request, false, null, transactionId);
            if (transactionId != null) {
                updateRuleCurrentUsed(rule, request);
            }
        }
    }

    private void saveHitDetail(LimitRule rule, LimitCheckRequest request, boolean isViolation, String errorCode, Long transactionId) {
        try {
            RuleHitDetail detail = RuleHitDetail.builder()
                    .ruleId(rule.getId())
                    .ruleName(rule.getRuleName())
                    .userId(request.getUserId())
                    .walletId(request.getWalletId())
                    .transactionId(transactionId)
                    .transactionAmount(request.getAmount())
                    .requestSnapshot(request.getRequestSnapshot() != null
                            ? request.getRequestSnapshot()
                            : toJson(request))
                    .errorCode(isViolation ? errorCode : null)
                    .build();
            ruleHitDetailRepository.save(detail);
        } catch (Exception e) {
            log.error("Failed to save rule hit detail for rule: {}", rule.getRuleName(), e);
        }
    }

    private void updateRuleCurrentUsed(LimitRule rule, LimitCheckRequest request) {
        BigDecimal increment = rule.getLimitType() == LimitType.COUNT
                ? BigDecimal.ONE
                : request.getAmount();
        BigDecimal newUsed = rule.getCurrentUsed().add(increment);
        rule.setCurrentUsed(newUsed);
        limitRuleRepository.save(rule);
        log.debug("Updated rule {} currentUsed to {}", rule.getRuleName(), newUsed);
    }

    private UserLevel parseUserLevel(String levelStr) {
        if (levelStr == null || levelStr.isEmpty()) {
            return null;
        }
        try {
            return UserLevel.valueOf(levelStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid user level: {}, defaulting to BRONZE", levelStr);
            return UserLevel.BRONZE;
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

    public Optional<LimitRule> findMatchedRule(LimitCheckRequest request) {
        List<LimitRule> candidates = findCandidateRules(request);
        List<LimitRule> resolved = resolveConflicts(candidates);
        return resolved.isEmpty() ? Optional.empty() : Optional.of(resolved.get(0));
    }
}
