package com.microcredit.creditapprovalengine.dto;

import com.microcredit.creditapprovalengine.enumpkg.ApprovalDecision;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;

import java.time.LocalDateTime;

public class ApplicationStatusResponse {
    private Long applicationId;
    private String status;
    private ApprovalDecision decision;
    private RiskCategory riskCategory;
    private double score;
    private LocalDateTime evaluatedAt;

    public ApplicationStatusResponse() {
    }

    public ApplicationStatusResponse(Long applicationId, String status, ApprovalDecision decision, RiskCategory riskCategory, double score, LocalDateTime evaluatedAt) {
        this.applicationId = applicationId;
        this.status = status;
        this.decision = decision;
        this.riskCategory = riskCategory;
        this.score = score;
        this.evaluatedAt = evaluatedAt;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ApprovalDecision getDecision() {
        return decision;
    }

    public void setDecision(ApprovalDecision decision) {
        this.decision = decision;
    }

    public RiskCategory getRiskCategory() {
        return riskCategory;
    }

    public void setRiskCategory(RiskCategory riskCategory) {
        this.riskCategory = riskCategory;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    @Override
    public String toString() {
        return "ApplicationStatusResponse{" +
                "applicationId=" + applicationId +
                ", status='" + status + '\'' +
                ", decision=" + decision +
                ", riskCategory=" + riskCategory +
                ", score=" + score +
                ", evaluatedAt=" + evaluatedAt +
                '}';
    }
}

