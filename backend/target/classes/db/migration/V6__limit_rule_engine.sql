CREATE SEQUENCE IF NOT EXISTS limit_rule_seq START WITH 1 INCREMENT BY 1;

CREATE SEQUENCE IF NOT EXISTS rule_hit_detail_seq START WITH 1 INCREMENT BY 1;

CREATE SEQUENCE IF NOT EXISTS rule_conflict_log_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE limit_rule
(
    id                  BIGINT                      NOT NULL,
    rule_name           VARCHAR(100)                 NOT NULL,
    description         VARCHAR(500),
    priority            INT                         NOT NULL DEFAULT 0,
    user_level          VARCHAR(50),
    role_type           VARCHAR(50),
    transaction_type_id BIGINT,
    time_window         VARCHAR(20)                 NOT NULL,
    limit_type          VARCHAR(20)                 NOT NULL,
    limit_value         DECIMAL                     NOT NULL,
    current_used          DECIMAL DEFAULT 0,
    status              VARCHAR(20)                 NOT NULL,
    effective_from      TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    effective_to        TIMESTAMP WITHOUT TIME ZONE,
    error_code          VARCHAR(100)                NOT NULL,
    is_active           BOOLEAN                   NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    version             INT                         NOT NULL DEFAULT 0,
    CONSTRAINT pk_limit_rule PRIMARY KEY (id)
);

CREATE TABLE rule_hit_detail
(
    id                  BIGINT                      NOT NULL,
    rule_id             BIGINT                      NOT NULL,
    rule_name           VARCHAR(100)                 NOT NULL,
    user_id             BIGINT                      NOT NULL,
    wallet_id           BIGINT,
    transaction_id      BIGINT,
    transaction_amount  DECIMAL,
    hit_time            TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    request_snapshot      TEXT,
    error_code          VARCHAR(100),
    CONSTRAINT pk_rule_hit_detail PRIMARY KEY (id)
);

CREATE TABLE rule_conflict_log
(
    id                  BIGINT                      NOT NULL,
    rule_1_id           BIGINT                      NOT NULL,
    rule_2_id           BIGINT                      NOT NULL,
    conflict_type       VARCHAR(50),
    conflict_reason     VARCHAR(500),
    resolved_rule_id    BIGINT,
    created_at          TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_rule_conflict_log PRIMARY KEY (id)
);

ALTER TABLE limit_rule
    ADD CONSTRAINT uc_limit_rule_name UNIQUE (rule_name);

CREATE INDEX idx_limit_rule_active ON limit_rule (is_active, status);

CREATE INDEX idx_limit_rule_user_level_role ON limit_rule (user_level, role_type, transaction_type_id);

CREATE INDEX idx_rule_hit_detail_user ON rule_hit_detail (user_id, hit_time);

CREATE INDEX idx_rule_hit_detail_rule ON rule_hit_detail (rule_id, hit_time);

CREATE INDEX idx_rule_conflict_log_created ON rule_conflict_log (created_at);

ALTER TABLE limit_rule
    ADD CONSTRAINT FK_LIMIT_RULE_ON_TRANSACTION_TYPE FOREIGN KEY (transaction_type_id) REFERENCES type (id);

ALTER TABLE rule_hit_detail
    ADD CONSTRAINT FK_RULE_HIT_DETAIL_ON_RULE FOREIGN KEY (rule_id) REFERENCES limit_rule (id);

ALTER TABLE rule_hit_detail
    ADD CONSTRAINT FK_RULE_HIT_DETAIL_ON_USER FOREIGN KEY (user_id) REFERENCES public."user" (id);

ALTER TABLE rule_hit_detail
    ADD CONSTRAINT FK_RULE_HIT_DETAIL_ON_WALLET FOREIGN KEY (wallet_id) REFERENCES wallet (id);

ALTER TABLE rule_hit_detail
    ADD CONSTRAINT FK_RULE_HIT_DETAIL_ON_TRANSACTION FOREIGN KEY (transaction_id) REFERENCES transaction (id);

ALTER TABLE rule_conflict_log
    ADD CONSTRAINT FK_RULE_CONFLICT_LOG_ON_RULE_1 FOREIGN KEY (rule_1_id) REFERENCES limit_rule (id);

ALTER TABLE rule_conflict_log
    ADD CONSTRAINT FK_RULE_CONFLICT_LOG_ON_RULE_2 FOREIGN KEY (rule_2_id) REFERENCES limit_rule (id);

ALTER TABLE rule_conflict_log
    ADD CONSTRAINT FK_RULE_CONFLICT_LOG_ON_RESOLVED_RULE FOREIGN KEY (resolved_rule_id) REFERENCES limit_rule (id);
