package com.github.yildizmy.ruleengine.dto.response;

import com.github.yildizmy.ruleengine.domain.enums.ConflictType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConflictCheckResult {

    private boolean hasConflict;
    private ConflictType conflictType;
    private String conflictReason;
    private List<Long> conflictingRuleIds;
}
