package com.github.yildizmy.ruleengine.dto.response;

import com.github.yildizmy.ruleengine.domain.enums.ConflictType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleConflictLogResponse {

    private Long id;
    private Long rule1Id;
    private String rule1Name;
    private Long rule2Id;
    private String rule2Name;
    private ConflictType conflictType;
    private String conflictReason;
    private Long resolvedRuleId;
    private String resolvedRuleName;
    private Instant createdAt;
}
