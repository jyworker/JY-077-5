package com.github.yildizmy.ruleengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleHitDetailResponse {

    private Long id;
    private Long ruleId;
    private String ruleName;
    private Long userId;
    private Long walletId;
    private Long transactionId;
    private BigDecimal transactionAmount;
    private Instant hitTime;
    private String requestSnapshot;
    private String errorCode;
}
