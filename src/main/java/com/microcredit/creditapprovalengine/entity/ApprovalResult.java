package com.microcredit.creditapprovalengine.entity;

import com.microcredit.creditapprovalengine.enumpkg.ApprovalDecision;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Transient;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

import com.microcredit.creditapprovalengine.dto.RuleEvaluationResult;

@Entity
@Table(name = "approval_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ApprovalResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private LoanApplication application;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 50)
    private ApprovalDecision decision;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_category", nullable = false, length = 50)
    private RiskCategory riskCategory;

    @PositiveOrZero
    @Column(name = "score", nullable = false)
    private double score;

    @NotBlank
    @Column(name = "remarks", nullable = false, length = 1000)
    private String remarks;

    @NotNull
    @Column(name = "evaluated_at", nullable = false)
    private LocalDateTime evaluatedAt;

    @NotNull
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private List<RuleEvaluationResult> allRuleResults;

    @PrePersist
    public void prePersist() {
        if (evaluatedAt == null) {
            evaluatedAt = LocalDateTime.now();
        }
    }
}

