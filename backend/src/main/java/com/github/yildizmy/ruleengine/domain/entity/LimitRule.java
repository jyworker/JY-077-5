package com.github.yildizmy.ruleengine.domain.entity;

import com.github.yildizmy.domain.entity.Type;
import com.github.yildizmy.ruleengine.domain.enums.LimitType;
import com.github.yildizmy.ruleengine.domain.enums.RuleStatus;
import com.github.yildizmy.ruleengine.domain.enums.TimeWindow;
import com.github.yildizmy.ruleengine.domain.enums.UserLevel;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = {"ruleName"})
@Table(name = "limit_rule")
public class LimitRule {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "limit_rule_seq_gen"
    )
    @SequenceGenerator(
            name = "limit_rule_seq_gen",
            sequenceName = "limit_rule_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "rule_name", length = 100, nullable = false, unique = true)
    private String ruleName;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_level", length = 50)
    private UserLevel userLevel;

    @Column(name = "role_type", length = 50)
    private String roleType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_type_id", referencedColumnName = "id")
    private Type transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_window", length = 20, nullable = false)
    private TimeWindow timeWindow;

    @Enumerated(EnumType.STRING)
    @Column(name = "limit_type", length = 20, nullable = false)
    private LimitType limitType;

    @Column(name = "limit_value", nullable = false)
    private BigDecimal limitValue;

    @Column(name = "current_used")
    @Builder.Default
    private BigDecimal currentUsed = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private RuleStatus status;

    @Column(name = "effective_from", nullable = false)
    private Instant effectiveFrom;

    @Column(name = "effective_to")
    private Instant effectiveTo;

    @Column(name = "error_code", length = 100, nullable = false)
    private String errorCode;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    @Builder.Default
    private Integer version = 0;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
