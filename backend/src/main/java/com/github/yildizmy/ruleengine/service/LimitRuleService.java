package com.github.yildizmy.ruleengine.service;

import com.github.yildizmy.config.MessageSourceConfig;
import com.github.yildizmy.domain.entity.Type;
import com.github.yildizmy.exception.NoSuchElementFoundException;
import com.github.yildizmy.repository.TypeRepository;
import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.enums.RuleStatus;
import com.github.yildizmy.ruleengine.domain.enums.UserLevel;
import com.github.yildizmy.ruleengine.dto.request.LimitRuleRequest;
import com.github.yildizmy.ruleengine.dto.response.ConflictCheckResult;
import com.github.yildizmy.ruleengine.dto.response.LimitRuleResponse;
import com.github.yildizmy.ruleengine.exception.RuleConflictException;
import com.github.yildizmy.ruleengine.repository.LimitRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static com.github.yildizmy.common.MessageKeys.ERROR_NOT_FOUND;

@Slf4j
@Service
@RequiredArgsConstructor
public class LimitRuleService {

    private final MessageSourceConfig messageConfig;
    private final LimitRuleRepository limitRuleRepository;
    private final TypeRepository typeRepository;
    private final RuleCacheManager ruleCacheManager;
    private final RuleConflictResolver conflictResolver;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public LimitRuleResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public LimitRuleResponse findByRuleName(String ruleName) {
        LimitRule rule = limitRuleRepository.findByRuleName(ruleName)
                .orElseThrow(() -> new NoSuchElementFoundException(messageConfig.getMessage(ERROR_NOT_FOUND)));
        return toResponse(rule);
    }

    @Transactional(readOnly = true)
    public Page<LimitRuleResponse> findAll(Pageable pageable) {
        return limitRuleRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<LimitRuleResponse> findActive(Pageable pageable) {
        return limitRuleRepository.findByIsActiveTrueAndStatus(RuleStatus.ACTIVE, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public Long create(LimitRuleRequest request) {
        if (limitRuleRepository.existsByRuleName(request.getRuleName())) {
            throw new RuleConflictException(
                    "Rule name already exists: " + request.getRuleName(),
                    null, null, "DUPLICATE_NAME"
            );
        }

        LimitRule rule = toEntity(request);

        ConflictCheckResult conflictCheck = conflictResolver.checkForConflicts(
                rule, limitRuleRepository.findAllActiveEffectiveRules(Instant.now())
        );
        if (conflictCheck.isHasConflict()) {
            log.warn("Conflict detected when creating rule {}: {}", request.getRuleName(), conflictCheck.getConflictReason());
        }

        rule = limitRuleRepository.save(rule);
        ruleCacheManager.invalidateCache();
        eventPublisher.publishEvent(new RuleUpdatedEvent(this, rule.getId(), "CREATE"));

        log.info("Limit rule created: {}", rule.getRuleName());
        return rule.getId();
    }

    @Transactional
    public void update(Long id, LimitRuleRequest request) {
        LimitRule existing = findEntityById(id);

        if (!existing.getRuleName().equals(request.getRuleName())
                && limitRuleRepository.existsByRuleName(request.getRuleName())) {
            throw new RuleConflictException(
                    "Rule name already exists: " + request.getRuleName(),
                    null, null, "DUPLICATE_NAME"
            );
        }

        updateEntityFromRequest(existing, request);

        ConflictCheckResult conflictCheck = conflictResolver.checkForConflicts(
                existing, limitRuleRepository.findAllActiveEffectiveRules(Instant.now())
        );
        if (conflictCheck.isHasConflict()) {
            log.warn("Conflict detected when updating rule {}: {}", request.getRuleName(), conflictCheck.getConflictReason());
        }

        limitRuleRepository.save(existing);
        ruleCacheManager.updateRuleInCache(existing);
        eventPublisher.publishEvent(new RuleUpdatedEvent(this, existing.getId(), "UPDATE"));

        log.info("Limit rule updated: {}", existing.getRuleName());
    }

    @Transactional
    public void delete(Long id) {
        LimitRule rule = findEntityById(id);
        limitRuleRepository.delete(rule);
        ruleCacheManager.removeRuleFromCache(id);
        eventPublisher.publishEvent(new RuleUpdatedEvent(this, id, "DELETE"));
        log.info("Limit rule deleted: {}", rule.getRuleName());
    }

    @Transactional
    public void activate(Long id) {
        LimitRule rule = findEntityById(id);
        rule.setIsActive(true);
        rule.setStatus(RuleStatus.ACTIVE);
        limitRuleRepository.save(rule);
        ruleCacheManager.updateRuleInCache(rule);
        eventPublisher.publishEvent(new RuleUpdatedEvent(this, id, "ACTIVATE"));
        log.info("Limit rule activated: {}", rule.getRuleName());
    }

    @Transactional
    public void deactivate(Long id) {
        LimitRule rule = findEntityById(id);
        rule.setIsActive(false);
        rule.setStatus(RuleStatus.INACTIVE);
        limitRuleRepository.save(rule);
        ruleCacheManager.removeRuleFromCache(id);
        eventPublisher.publishEvent(new RuleUpdatedEvent(this, id, "DEACTIVATE"));
        log.info("Limit rule deactivated: {}", rule.getRuleName());
    }

    @Transactional
    public void refreshCache() {
        ruleCacheManager.refreshCache();
    }

    private LimitRule findEntityById(Long id) {
        return limitRuleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementFoundException(messageConfig.getMessage(ERROR_NOT_FOUND)));
    }

    private LimitRule toEntity(LimitRuleRequest request) {
        Type transactionType = null;
        if (request.getTransactionTypeId() != null) {
            transactionType = typeRepository.findById(request.getTransactionTypeId())
                    .orElseThrow(() -> new NoSuchElementFoundException(messageConfig.getMessage(ERROR_NOT_FOUND)));
        }

        return LimitRule.builder()
                .ruleName(request.getRuleName())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : 0)
                .userLevel(request.getUserLevel())
                .roleType(request.getRoleType())
                .transactionType(transactionType)
                .timeWindow(request.getTimeWindow())
                .limitType(request.getLimitType())
                .limitValue(request.getLimitValue())
                .status(request.getStatus())
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .errorCode(request.getErrorCode())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
    }

    private void updateEntityFromRequest(LimitRule entity, LimitRuleRequest request) {
        Type transactionType = null;
        if (request.getTransactionTypeId() != null) {
            transactionType = typeRepository.findById(request.getTransactionTypeId())
                    .orElseThrow(() -> new NoSuchElementFoundException(messageConfig.getMessage(ERROR_NOT_FOUND)));
        }

        entity.setRuleName(request.getRuleName());
        entity.setDescription(request.getDescription());
        entity.setPriority(request.getPriority() != null ? request.getPriority() : 0);
        entity.setUserLevel(request.getUserLevel());
        entity.setRoleType(request.getRoleType());
        entity.setTransactionType(transactionType);
        entity.setTimeWindow(request.getTimeWindow());
        entity.setLimitType(request.getLimitType());
        entity.setLimitValue(request.getLimitValue());
        entity.setStatus(request.getStatus());
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        entity.setErrorCode(request.getErrorCode());
        entity.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
    }

    private LimitRuleResponse toResponse(LimitRule entity) {
        return LimitRuleResponse.builder()
                .id(entity.getId())
                .ruleName(entity.getRuleName())
                .description(entity.getDescription())
                .priority(entity.getPriority())
                .userLevel(entity.getUserLevel())
                .roleType(entity.getRoleType())
                .transactionTypeId(entity.getTransactionType() != null ? entity.getTransactionType().getId() : null)
                .transactionTypeName(entity.getTransactionType() != null ? entity.getTransactionType().getName() : null)
                .timeWindow(entity.getTimeWindow())
                .limitType(entity.getLimitType())
                .limitValue(entity.getLimitValue())
                .currentUsed(entity.getCurrentUsed())
                .status(entity.getStatus())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .errorCode(entity.getErrorCode())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .version(entity.getVersion())
                .build();
    }
}
