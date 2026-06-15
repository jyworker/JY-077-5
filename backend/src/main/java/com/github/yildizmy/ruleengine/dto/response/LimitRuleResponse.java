package com.github.yildizmy.ruleengine.dto.response;

import com.github.yildizmy.ruleengine.domain.enums.LimitType;
import com.github.yildizmy.ruleengine.domain.enums.RuleStatus;
import com.github.yildizmy.ruleengine.domain.enums.TimeWindow;
import com.github.yildizmy.ruleengine.domain.enums.UserLevel;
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
public class LimitRuleResponse {

    private Long id;
    private String ruleName;
    private String description;
    private Integer priority;
    private UserLevel userLevel;
    private String roleType;
    private Long transactionTypeId;
    private String transactionTypeName;
    private TimeWindow timeWindow;
    private LimitType limitType;
    private BigDecimal limitValue;
    private BigDecimal currentUsed;
    private RuleStatus status;
    private Instant effectiveFrom;
    private Instant effectiveTo;
    private String errorCode;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer version;
}
