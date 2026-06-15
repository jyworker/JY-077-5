package com.github.yildizmy.ruleengine.service;

import com.github.yildizmy.ruleengine.domain.entity.LimitRule;
import com.github.yildizmy.ruleengine.domain.entity.RuleConflictLog;
import com.github.yildizmy.ruleengine.dto.response.RuleConflictLogResponse;
import com.github.yildizmy.ruleengine.repository.LimitRuleRepository;
import com.github.yildizmy.ruleengine.repository.RuleConflictLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleConflictLogService {

    private final RuleConflictLogRepository conflictLogRepository;
    private final LimitRuleRepository limitRuleRepository;

    @Transactional(readOnly = true)
    public Page<RuleConflictLogResponse> findAll(Pageable pageable) {
        return conflictLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<RuleConflictLogResponse> findByRuleId(Long ruleId, Pageable pageable) {
        return conflictLogRepository.findByRule1IdOrRule2IdOrderByCreatedAtDesc(ruleId, ruleId, pageable)
                .map(this::toResponse);
    }

    private RuleConflictLogResponse toResponse(RuleConflictLog entity) {
        String rule1Name = limitRuleRepository.findById(entity.getRule1Id())
                .map(LimitRule::getRuleName).orElse("Unknown");
        String rule2Name = limitRuleRepository.findById(entity.getRule2Id())
                .map(LimitRule::getRuleName).orElse("Unknown");
        String resolvedRuleName = entity.getResolvedRuleId() != null
                ? limitRuleRepository.findById(entity.getResolvedRuleId())
                .map(LimitRule::getRuleName).orElse("Unknown")
                : null;

        return RuleConflictLogResponse.builder()
                .id(entity.getId())
                .rule1Id(entity.getRule1Id())
                .rule1Name(rule1Name)
                .rule2Id(entity.getRule2Id())
                .rule2Name(rule2Name)
                .conflictType(entity.getConflictType())
                .conflictReason(entity.getConflictReason())
                .resolvedRuleId(entity.getResolvedRuleId())
                .resolvedRuleName(resolvedRuleName)
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
