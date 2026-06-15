package com.github.yildizmy.ruleengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplayStepResponse {

    private Instant originalHitTime;
    private BigDecimal originalAmount;
    private String originalRequestSnapshot;
    private Boolean passed;
    private List<String> hitRuleNames;
    private List<String> errorCodes;
    private String conflictResolutionNote;
}
