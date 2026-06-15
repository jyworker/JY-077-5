package com.github.yildizmy.ruleengine.domain.entity;

import com.github.yildizmy.ruleengine.domain.enums.ConflictType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = {"id"})
@Table(name = "rule_conflict_log")
public class RuleConflictLog {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "rule_conflict_log_seq_gen"
    )
    @SequenceGenerator(
            name = "rule_conflict_log_seq_gen",
            sequenceName = "rule_conflict_log_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "rule_1_id", nullable = false)
    private Long rule1Id;

    @Column(name = "rule_2_id", nullable = false)
    private Long rule2Id;

    @Enumerated(EnumType.STRING)
    @Column(name = "conflict_type", length = 50)
    private ConflictType conflictType;

    @Column(name = "conflict_reason", length = 500)
    private String conflictReason;

    @Column(name = "resolved_rule_id")
    private Long resolvedRuleId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
