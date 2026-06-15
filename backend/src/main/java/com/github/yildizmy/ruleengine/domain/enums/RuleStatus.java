package com.github.yildizmy.ruleengine.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleStatus {

    DRAFT("Draft"),
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    EXPIRED("Expired");

    private final String label;
}
