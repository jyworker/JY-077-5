package com.github.yildizmy.ruleengine.tool;

import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.entity.RuleConflictLog;
import com.github.yildizmy.ruleengine.domain.entity.RuleHitDetail;
import com.github.yildizmy.ruleengine.domain.enums.ConflictType;
import com.github.yildizmy.ruleengine.domain.enums.LimitType;
import com.github.yildizmy.ruleengine.dto.request.RuleReplayRequest;
import com.github.yildizmy.ruleengine.dto.response.ConflictCheckResult;
import com.github.yildizmy.ruleengine.dto.response.ReplayResultResponse;
import com.github.yildizmy.ruleengine.dto.response.ReplayStepResponse;
import com.github.yildizmy.ruleengine.repository.LimitRuleRepository;
import com.github.yildizmy.ruleengine.repository.RuleConflictLogRepository;
import com.github.yildizmy.ruleengine.repository.RuleHitDetailRepository;
import com.github.yildizmy.ruleengine.service.RuleCacheManager;
import com.github.yildizmy.ruleengine.service.RuleConflictResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class RuleConflictReplayTool {

    private final RuleHitDetailRepository hitDetailRepository;
    private final LimitRuleRepository limitRuleRepository;
    private final RuleConflictLogRepository conflictLogRepository;
    private final RuleCacheManager ruleCacheManager;
    private final RuleConflictResolver conflictResolver;

    public ReplayResultResponse replayUserHistory(RuleReplayRequest request) {
        log.info("Starting rule conflict replay for user {} from {} to {}",
                request.getUserId(), request.getStartTime(), request.getEndTime());

        List<RuleHitDetail> historyHits = hitDetailRepository.findByUserIdAndHitTimeBetween(
                request.getUserId(), request.getStartTime(), request.getEndTime()
        );

        List<LimitRule> currentRules = ruleCacheManager.getActiveRules();

        List<ReplayStepResponse> steps = new ArrayList<>();
        int hitCount = 0;
        int passedCount = 0;

        Map<Long, BigDecimal> runningCounts = new HashMap<>();
        Map<Long, BigDecimal> runningAmounts = new HashMap<>();

        for (RuleHitDetail hit : historyHits) {
            ReplayStepResponse step = replaySingleHit(hit, currentRules, runningCounts, runningAmounts);
            steps.add(step);
            if (step.getPassed()) {
                passedCount++;
            } else {
                hitCount++;
            }
        }

        ReplayResultResponse result = ReplayResultResponse.builder()
                .userId(request.getUserId())
                .totalReplayed(historyHits.size())
                .hitCount(hitCount)
                .passedCount(passedCount)
                .steps(steps)
                .build();

        log.info("Replay completed: total={}, hit={}, passed={}",
                result.getTotalReplayed(), hitCount, passedCount);

        return result;
    }

    private ReplayStepResponse replaySingleHit(
            RuleHitDetail hit,
            List<LimitRule> currentRules,
            Map<Long, BigDecimal> runningCounts,
            Map<Long, BigDecimal> runningAmounts) {

        List<LimitRule> matchedRules = new ArrayList<>();
        for (LimitRule rule : currentRules) {
            if (isRuleApplicable(rule, hit)) {
                matchedRules.add(rule);
            }
        }

        List<LimitRule> resolved = resolveConflictsDuringReplay(matchedRules);

        List<String> hitRuleNames = new ArrayList<>();
        List<String> errorCodes = new ArrayList<>();
        boolean passed = true;
        StringBuilder conflictNote = new StringBuilder();

        for (LimitRule rule : resolved) {
            Instant windowStart = hit.getHitTime().minus(rule.getTimeWindow().getDuration());
            BigDecimal projectedUsed;

            if (rule.getLimitType() == LimitType.COUNT) {
                BigDecimal currentCount = runningCounts.getOrDefault(rule.getId(), BigDecimal.ZERO);
                projectedUsed = currentCount.add(BigDecimal.ONE);
                runningCounts.put(rule.getId(), projectedUsed);
            } else {
                BigDecimal currentAmount = runningAmounts.getOrDefault(rule.getId(), BigDecimal.ZERO);
                projectedUsed = currentAmount.add(hit.getTransactionAmount() != null ? hit.getTransactionAmount() : BigDecimal.ZERO);
                runningAmounts.put(rule.getId(), projectedUsed);
            }

            if (projectedUsed.compareTo(rule.getLimitValue()) > 0) {
                passed = false;
                hitRuleNames.add(rule.getRuleName());
                errorCodes.add(rule.getErrorCode());
            }
        }

        if (matchedRules.size() > resolved.size()) {
            conflictNote.append("Conflict resolved: ").append(matchedRules.size())
                    .append(" rules matched, ").append(resolved.size()).append(" applied.");
        }

        return ReplayStepResponse.builder()
                .originalHitTime(hit.getHitTime())
                .originalAmount(hit.getTransactionAmount())
                .originalRequestSnapshot(hit.getRequestSnapshot())
                .passed(passed)
                .hitRuleNames(hitRuleNames)
                .errorCodes(errorCodes)
                .conflictResolutionNote(conflictNote.length() > 0 ? conflictNote.toString() : null)
                .build();
    }

    private boolean isRuleApplicable(LimitRule rule, RuleHitDetail hit) {
        if (!rule.getIsActive()) return false;
        if (rule.getEffectiveFrom().isAfter(hit.getHitTime())) return false;
        if (rule.getEffectiveTo() != null && rule.getEffectiveTo().isBefore(hit.getHitTime())) return false;
        return true;
    }

    private List<LimitRule> resolveConflictsDuringReplay(List<LimitRule> rules) {
        if (rules.size() <= 1) return rules;

        List<LimitRule> resolved = new ArrayList<>();
        List<LimitRule> remaining = new ArrayList<>(rules);

        while (!remaining.isEmpty()) {
            LimitRule current = remaining.remove(0);
            LimitRule winner = current;

            for (int i = remaining.size() - 1; i >= 0; i--) {
                LimitRule other = remaining.get(i);
                ConflictCheckResult check = conflictResolver.checkForConflicts(winner, List.of(other));
                if (check.isHasConflict()) {
                    winner = conflictResolver.resolveBySpecificity(winner, other);
                    remaining.remove(i);
                }
            }
            resolved.add(winner);
        }
        return resolved;
    }

    public List<RuleConflictLog> analyzeConflictsInRange(Instant startTime, Instant endTime) {
        return conflictLogRepository.findByCreatedAtBetween(startTime, endTime);
    }

    public String generateConflictReport(Instant startTime, Instant endTime) {
        List<RuleConflictLog> logs = analyzeConflictsInRange(startTime, endTime);
        Map<ConflictType, Integer> typeCounts = new EnumMap<>(ConflictType.class);

        for (RuleConflictLog log : logs) {
            ConflictType type = log.getConflictType();
            typeCounts.merge(type, 1, Integer::sum);
        }

        StringBuilder report = new StringBuilder();
        report.append("=== Rule Conflict Report ===\n");
        report.append("Time Range: ").append(startTime).append(" to ").append(endTime).append("\n");
        report.append("Total Conflicts: ").append(logs.size()).append("\n\n");
        report.append("By Type:\n");
        for (Map.Entry<ConflictType, Integer> entry : typeCounts.entrySet()) {
            report.append("  ").append(entry.getKey().getLabel()).append(": ").append(entry.getValue()).append("\n");
        }
        report.append("\nRecent Conflicts:\n");
        logs.stream()
                .sorted(Comparator.comparing(RuleConflictLog::getCreatedAt).reversed())
                .limit(10)
                .forEach(log -> report.append("  [").append(log.getCreatedAt()).append("] ")
                        .append("Rule ").append(log.getRule1Id()).append(" vs ")
                        .append(log.getRule2Id()).append(" - ")
                        .append(log.getConflictReason()).append("\n"));

        return report.toString();
    }
}
