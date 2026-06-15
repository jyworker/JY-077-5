package com.github.yildizmy.ruleengine.service;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RuleUpdatedEvent extends ApplicationEvent {

    private final Long ruleId;
    private final String action;

    public RuleUpdatedEvent(Object source, Long ruleId, String action) {
        super(source);
        this.ruleId = ruleId;
        this.action = action;
    }
}
