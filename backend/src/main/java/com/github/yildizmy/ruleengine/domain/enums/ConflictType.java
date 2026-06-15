package com.github.yildizmy.ruleengine.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ConflictType {

    OVERLAPPING_USER_LEVEL("Overlapping User Level"),
    OVERLAPPING_ROLE("Overlapping Role"),
    OVERLAPPING_TRANSACTION_TYPE("Overlapping Transaction Type"),
    OVERLAPPING_TIME_WINDOW("Overlapping Time Window"),
    DUPLICATE_LIMIT_VALUE("Duplicate Limit Value"),
    OTHER("Other");

    private final String label;
}
