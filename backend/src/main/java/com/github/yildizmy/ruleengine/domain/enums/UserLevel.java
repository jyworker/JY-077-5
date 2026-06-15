package com.github.yildizmy.ruleengine.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserLevel {

    BRONZE("Bronze", 1),
    SILVER("Silver", 2),
    GOLD("Gold", 3),
    PLATINUM("Platinum", 4),
    DIAMOND("Diamond", 5);

    private final String label;
    private final int rank;
}
