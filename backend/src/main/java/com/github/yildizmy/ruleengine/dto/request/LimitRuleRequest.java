package com.github.yildizmy.ruleengine.dto.request;

import com.github.yildizmy.ruleengine.domain.enums.LimitType;
import com.github.yildizmy.ruleengine.domain.enums.RuleStatus;
import com.github.yildizmy.ruleengine.domain.enums.TimeWindow;
import com.github.yildizmy.ruleengine.domain.enums.UserLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class LimitRuleRequest {

    @NotBlank
    private String ruleName;

    private String description;

    @Builder.Default
    private Integer priority = 0;

    private UserLevel userLevel;

    private String roleType;

    private Long transactionTypeId;

    @NotNull
    private TimeWindow timeWindow;

    @NotNull
    private LimitType limitType;

    @NotNull
    private BigDecimal limitValue;

    @NotNull
    private RuleStatus status;

    @NotNull
    private Instant effectiveFrom;

    private Instant effectiveTo;

    @NotBlank
    private String errorCode;

    @Builder.Default
    private Boolean isActive = true;
}
