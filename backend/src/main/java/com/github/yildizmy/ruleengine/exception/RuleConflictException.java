package com.github.yildizmy.ruleengine.exception;

public class RuleConflictException extends RuntimeException {

    private final Long rule1Id;
    private final Long rule2Id;
    private final String conflictType;

    public RuleConflictException(String message, Long rule1Id, Long rule2Id, String conflictType) {
        super(message);
        this.rule1Id = rule1Id;
        this.rule2Id = rule2Id;
        this.conflictType = conflictType;
    }

    public Long getRule1Id() {
        return rule1Id;
    }

    public Long getRule2Id() {
        return rule2Id;
    }

    public String getConflictType() {
        return conflictType;
    }
}
