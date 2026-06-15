package com.github.yildizmy.ruleengine.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;

@Getter
@AllArgsConstructor
public enum TimeWindow {

    PER_MINUTE("Per Minute", Duration.ofMinutes(1)),
    PER_HOUR("Per Hour", Duration.ofHours(1)),
    PER_DAY("Per Day", Duration.ofDays(1)),
    PER_WEEK("Per Week", Duration.ofDays(7)),
    PER_MONTH("Per Month", Duration.ofDays(30));

    private final String label;
    private final Duration duration;
}
