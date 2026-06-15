package com.github.yildizmy.ruleengine.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitCheckRequest {

    @NotNull
    private Long userId;

    private Long walletId;

    private String userLevel;

    private String roleType;

    private Long transactionTypeId;

    @NotNull
    private BigDecimal amount;

    private String requestSnapshot;
}
