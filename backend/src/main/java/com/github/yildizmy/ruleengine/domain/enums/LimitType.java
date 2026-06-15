package com.github.yildizmy.ruleengine.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LimitType {

    COUNT("Count Limit"),
    AMOUNT("Amount Limit");

    private final String label;
}
