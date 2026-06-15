package com.github.yildizmy.ruleengine.service;

import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.enums.RuleStatus;
import com.github.yildizmy.ruleengine.repository.LimitRuleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleCacheManager {

    private final LimitRuleRepository limitRuleRepository;

    private final AtomicReference<List<LimitRule>> activeRulesCache = new AtomicReference<>(new CopyOnWriteArrayList<>());

    @PostConstruct
    public void init() {
        refreshCache();
        log.info("RuleCacheManager initialized with {} active rules", activeRulesCache.get().size());
    }

    public List<LimitRule> getActiveRules() {
        return activeRulesCache.get();
    }

    public void refreshCache() {
        List<LimitRule> rules = limitRuleRepository.findAllActiveEffectiveRules(Instant.now());
        activeRulesCache.set(new CopyOnWriteArrayList<>(rules));
        log.info("Rule cache refreshed, {} active rules loaded", rules.size());
    }

    @Scheduled(fixedRateString = "${rule.engine.cache.refresh.ms:30000}")
    public void scheduledRefresh() {
        refreshCache();
    }

    public void invalidateCache() {
        refreshCache();
        log.info("Rule cache invalidated and refreshed");
    }

    public void updateRuleInCache(LimitRule rule) {
        List<LimitRule> currentRules = new CopyOnWriteArrayList<>(activeRulesCache.get());
        currentRules.removeIf(r -> r.getId().equals(rule.getId()));
        if (rule.getIsActive() && rule.getStatus() == RuleStatus.ACTIVE
                && rule.getEffectiveFrom().isBefore(Instant.now())
                && (rule.getEffectiveTo() == null || rule.getEffectiveTo().isAfter(Instant.now()))) {
            currentRules.add(rule);
            currentRules.sort((r1, r2) -> {
                int priorityCompare = r2.getPriority().compareTo(r1.getPriority());
                return priorityCompare != 0 ? priorityCompare : r1.getId().compareTo(r2.getId());
            });
        }
        activeRulesCache.set(currentRules);
        log.info("Rule cache updated for rule: {}", rule.getRuleName());
    }

    public void removeRuleFromCache(Long ruleId) {
        List<LimitRule> currentRules = new CopyOnWriteArrayList<>(activeRulesCache.get());
        currentRules.removeIf(r -> r.getId().equals(ruleId));
        activeRulesCache.set(currentRules);
        log.info("Rule removed from cache: ruleId={}", ruleId);
    }

    @EventListener
    public void handleRuleUpdatedEvent(RuleUpdatedEvent event) {
        log.info("Received rule update event: ruleId={}, action={}", event.getRuleId(), event.getAction());
        switch (event.getAction()) {
            case "CREATE", "ACTIVATE" -> refreshCache();
            case "UPDATE" -> refreshCache();
            case "DELETE", "DEACTIVATE" -> removeRuleFromCache(event.getRuleId());
            default -> refreshCache();
        }
    }
}
