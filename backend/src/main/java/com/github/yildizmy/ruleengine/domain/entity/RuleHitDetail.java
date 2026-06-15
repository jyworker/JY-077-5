package com.github.yildizmy.ruleengine.domain.entity;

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
@EqualsAndHashCode(of = {"id"})
@Table(name = "rule_hit_detail")
public class RuleHitDetail {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "rule_hit_detail_seq_gen"
    )
    @SequenceGenerator(
            name = "rule_hit_detail_seq_gen",
            sequenceName = "rule_hit_detail_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "rule_id", nullable = false)
    private Long ruleId;

    @Column(name = "rule_name", length = 100, nullable = false)
    private String ruleName;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "wallet_id")
    private Long walletId;

    @Column(name = "transaction_id")
    private Long transactionId;

    @Column(name = "transaction_amount")
    private BigDecimal transactionAmount;

    @Column(name = "hit_time", nullable = false)
    private Instant hitTime;

    @Column(name = "request_snapshot", columnDefinition = "TEXT")
    private String requestSnapshot;

    @Column(name = "error_code", length = 100)
    private String errorCode;

    @PrePersist
    protected void onCreate() {
        hitTime = Instant.now();
    }
}
