package com.github.yildizmy.ruleengine.service;

import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.entity.RuleConflictLog;
import com.github.yildizmy.ruleengine.domain.enums.ConflictType;
import com.github.yildizmy.ruleengine.dto.response.ConflictCheckResult;
import com.github.yildizmy.ruleengine.repository.LimitRuleRepository;
import com.github.yildizmy.ruleengine.repository.RuleConflictLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleConflictResolver {

    private final LimitRuleRepository limitRuleRepository;
    private final RuleConflictLogRepository conflictLogRepository;

    public ConflictCheckResult checkForConflicts(LimitRule newRule, List<LimitRule> existingRules) {
        for (LimitRule existing : existingRules) {
            if (existing.getId().equals(newRule.getId())) {
                continue;
            }
            ConflictCheckResult result = checkPairConflict(newRule, existing);
            if (result.isHasConflict()) {
                return result;
            }
        }
        return ConflictCheckResult.builder()
                .hasConflict(false)
                .conflictingRuleIds(new ArrayList<>())
                .build();
    }

    private ConflictCheckResult checkPairConflict(LimitRule rule1, LimitRule rule2) {
        boolean userLevelConflict = (rule1.getUserLevel() == null && rule2.getUserLevel() == null)
                || (rule1.getUserLevel() != null && rule1.getUserLevel().equals(rule2.getUserLevel()));

        boolean roleConflict = (rule1.getRoleType() == null && rule2.getRoleType() == null)
                || (rule1.getRoleType() != null && rule1.getRoleType().equals(rule2.getRoleType()));

        Long type1Id = rule1.getTransactionType() != null ? rule1.getTransactionType().getId() : null;
        Long type2Id = rule2.getTransactionType() != null ? rule2.getTransactionType().getId() : null;
        boolean typeConflict = (type1Id == null && type2Id == null)
                || (type1Id != null && type1Id.equals(type2Id));

        boolean timeWindowConflict = rule1.getTimeWindow().equals(rule2.getTimeWindow());
        boolean limitTypeConflict = rule1.getLimitType().equals(rule2.getLimitType());

        ConflictType detectedType = null;
        String reason = null;

        if (userLevelConflict && roleConflict && typeConflict && timeWindowConflict && limitTypeConflict) {
            if (!Objects.equals(rule1.getLimitValue(), rule2.getLimitValue())) {
                detectedType = ConflictType.OVERLAPPING_TIME_WINDOW;
                reason = String.format("Rules overlap in all dimensions but have different limit values: %s vs %s",
                        rule1.getLimitValue(), rule2.getLimitValue());
            } else if (!rule1.getPriority().equals(rule2.getPriority())) {
                detectedType = ConflictType.OTHER;
                reason = "Rules have identical conditions but different priorities";
            } else {
                detectedType = ConflictType.DUPLICATE_LIMIT_VALUE;
                reason = "Duplicate rule with identical conditions and limit values";
            }
        } else if (userLevelConflict && roleConflict && typeConflict && limitTypeConflict) {
            detectedType = ConflictType.OVERLAPPING_TIME_WINDOW;
            reason = "Rules overlap in user scope but apply to different time windows";
        }

        if (detectedType != null) {
            List<Long> conflictingIds = new ArrayList<>();
            conflictingIds.add(rule2.getId());
            return ConflictCheckResult.builder()
                    .hasConflict(true)
                    .conflictType(detectedType)
                    .conflictReason(reason)
                    .conflictingRuleIds(conflictingIds)
                    .build();
        }

        return ConflictCheckResult.builder()
                .hasConflict(false)
                .conflictingRuleIds(new ArrayList<>())
                .build();
    }

    public LimitRule resolveByPriority(LimitRule rule1, LimitRule rule2) {
        int priorityCompare = rule2.getPriority().compareTo(rule1.getPriority());
        if (priorityCompare != 0) {
            return priorityCompare > 0 ? rule2 : rule1;
        }
        return rule1.getId() < rule2.getId() ? rule1 : rule2;
    }

    public LimitRule resolveBySpecificity(LimitRule rule1, LimitRule rule2) {
        int score1 = calculateSpecificity(rule1);
        int score2 = calculateSpecificity(rule2);
        if (score1 != score2) {
            return score1 > score2 ? rule1 : rule2;
        }
        return resolveByPriority(rule1, rule2);
    }

    private int calculateSpecificity(LimitRule rule) {
        int score = 0;
        if (rule.getUserLevel() != null) score += 4;
        if (rule.getRoleType() != null) score += 2;
        if (rule.getTransactionType() != null) score += 1;
        return score;
    }

    public void logConflict(LimitRule rule1, LimitRule rule2, ConflictType type, String reason, LimitRule resolved) {
        RuleConflictLog conflictLog = RuleConflictLog.builder()
                .rule1Id(rule1.getId())
                .rule2Id(rule2.getId())
                .conflictType(type)
                .conflictReason(reason)
                .resolvedRuleId(resolved != null ? resolved.getId() : null)
                .build();
        conflictLogRepository.save(conflictLog);
        log.info("Conflict logged between rules {} and {} (type: {}), resolved by: {}",
                rule1.getRuleName(), rule2.getRuleName(), type,
                resolved != null ? resolved.getRuleName() : "none");
    }
}
