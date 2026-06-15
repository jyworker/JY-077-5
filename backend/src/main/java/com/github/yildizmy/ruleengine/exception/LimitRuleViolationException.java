package com.github.yildizmy.ruleengine.exception;

public class LimitRuleViolationException extends RuntimeException {

    private final String errorCode;
    private final Long ruleId;
    private final String ruleName;

    public LimitRuleViolationException(String message, String errorCode, Long ruleId, String ruleName) {
        super(message);
        this.errorCode = errorCode;
        this.ruleId = ruleId;
        this.ruleName = ruleName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Long getRuleId() {
        return ruleId;
    }

    public String getRuleName() {
        return ruleName;
    }
}
