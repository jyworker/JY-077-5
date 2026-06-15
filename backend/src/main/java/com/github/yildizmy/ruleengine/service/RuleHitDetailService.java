package com.github.yildizmy.ruleengine.service;

import com.github.yildizmy.ruleengine.domain.entity.RuleHitDetail;
import com.github.yildizmy.ruleengine.dto.response.RuleHitDetailResponse;
import com.github.yildizmy.ruleengine.repository.RuleHitDetailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleHitDetailService {

    private final RuleHitDetailRepository ruleHitDetailRepository;

    @Transactional(readOnly = true)
    public Page<RuleHitDetailResponse> findByUserId(Long userId, Pageable pageable) {
        return ruleHitDetailRepository.findByUserId(userId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<RuleHitDetailResponse> findByRuleId(Long ruleId, Pageable pageable) {
        return ruleHitDetailRepository.findByRuleId(ruleId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<RuleHitDetailResponse> findByUserIdLatest(Long userId) {
        return ruleHitDetailRepository.findByUserIdOrderByHitTimeDesc(userId)
                .stream()
                .limit(100)
                .map(this::toResponse)
                .toList();
    }

    private RuleHitDetailResponse toResponse(RuleHitDetail entity) {
        return RuleHitDetailResponse.builder()
                .id(entity.getId())
                .ruleId(entity.getRuleId())
                .ruleName(entity.getRuleName())
                .userId(entity.getUserId())
                .walletId(entity.getWalletId())
                .transactionId(entity.getTransactionId())
                .transactionAmount(entity.getTransactionAmount())
                .hitTime(entity.getHitTime())
                .requestSnapshot(entity.getRequestSnapshot())
                .errorCode(entity.getErrorCode())
                .build();
    }
}
