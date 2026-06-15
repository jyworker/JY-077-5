package com.github.yildizmy.ruleengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitRuleViolationResponse {

    private String errorCode;
    private String localizedMessage;
    private Long ruleId;
    private String ruleName;
}
