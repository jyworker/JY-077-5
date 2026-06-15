package com.github.yildizmy.common;

/**
 * Keeps all message keys in one place.
 */
public final class MessageKeys {

    private MessageKeys() {
        throw new UnsupportedOperationException();
    }

    // info messages
    public static final String INFO_USER_LOGIN = "info.user.login";
    public static final String INFO_USER_CREATED = "info.user.created";
    public static final String INFO_WALLET_CREATED = "info.wallet.created";
    public static final String INFO_TRANSACTION_CREATED = "info.transaction.created";
    public static final String INFO_WALLET_UPDATED = "info.wallet.updated";
    public static final String INFO_WALLET_DELETED = "info.wallet.deleted";
    public static final String INFO_WALLET_BALANCE_UPDATED = "info.wallet.balance.updated";
    public static final String INFO_WALLET_BALANCES_UPDATED = "info.wallet.balances.updated";

    // exception messages
    public static final String ERROR_UNKNOWN = "error.unknown";
    public static final String ERROR_UNAUTHORIZED = "error.unauthorized";
    public static final String ERROR_UNAUTHORIZED_DETAILS = "error.unauthorized.details";
    public static final String ERROR_AUTH_SETUP = "error.auth.setup";
    public static final String ERROR_USERNAME_NOT_FOUND = "error.username.not.found";
    public static final String ERROR_JWT_INVALID_SIGNATURE = "error.jwt.invalid.signature";
    public static final String ERROR_JWT_INVALID_TOKEN = "error.jwt.invalid.token";
    public static final String ERROR_JWT_EXPIRED = "error.jwt.expired";
    public static final String ERROR_JWT_UNSUPPORTED = "error.jwt.unsupported";
    public static final String ERROR_JWT_EMPTY_CLAIMS = "error.jwt.empty.claims";
    public static final String ERROR_VALIDATION = "error.validation";
    public static final String ERROR_METHOD_ARGUMENT = "error.method.argument";
    public static final String ERROR_FIELD_VALIDATION = "error.field.validation";
    public static final String ERROR_ALREADY_EXISTS = "error.already.exists";
    public static final String ERROR_USERNAME_EXISTS = "error.username.exists";
    public static final String ERROR_EMAIL_EXISTS = "error.email.exists";
    public static final String ERROR_WALLET_IBAN_EXISTS = "error.wallet.iban.exists";
    public static final String ERROR_WALLET_NAME_EXISTS = "error.wallet.name.exists";
    public static final String ERROR_NOT_FOUND = "error.not.found";
    public static final String ERROR_NO_RECORDS = "error.no.records";
    public static final String ERROR_WALLET_NOT_FOUND = "error.wallet.not.found";
    public static final String ERROR_TRANSACTION_NOT_FOUND = "error.transaction.not.found";
    public static final String ERROR_INSUFFICIENT_FUNDS = "error.insufficient.funds";

    public static final String ERROR_LIMIT_RULE_VIOLATION = "error.limit.rule.violation";
    public static final String ERROR_LIMIT_RULE_VIOLATION_DAILY_AMOUNT = "error.limit.rule.violation.daily.amount";
    public static final String ERROR_LIMIT_RULE_VIOLATION_DAILY_COUNT = "error.limit.rule.violation.daily.count";
    public static final String ERROR_LIMIT_RULE_VIOLATION_HOURLY_AMOUNT = "error.limit.rule.violation.hourly.amount";
    public static final String ERROR_LIMIT_RULE_VIOLATION_HOURLY_COUNT = "error.limit.rule.violation.hourly.count";
    public static final String ERROR_LIMIT_RULE_VIOLATION_PER_TRANSACTION = "error.limit.rule.violation.per.transaction";
    public static final String ERROR_LIMIT_RULE_CONFLICT = "error.limit.rule.conflict";
    public static final String ERROR_LIMIT_RULE_NOT_FOUND = "error.limit.rule.not.found";
    public static final String ERROR_LIMIT_RULE_NAME_EXISTS = "error.limit.rule.name.exists";
    public static final String INFO_LIMIT_RULE_CREATED = "info.limit.rule.created";
    public static final String INFO_LIMIT_RULE_UPDATED = "info.limit.rule.updated";
    public static final String INFO_LIMIT_RULE_DELETED = "info.limit.rule.deleted";
    public static final String INFO_LIMIT_RULE_ACTIVATED = "info.limit.rule.activated";
    public static final String INFO_LIMIT_RULE_DEACTIVATED = "info.limit.rule.deactivated";
    public static final String INFO_LIMIT_RULE_CACHE_REFRESHED = "info.limit.rule.cache.refreshed";
}
