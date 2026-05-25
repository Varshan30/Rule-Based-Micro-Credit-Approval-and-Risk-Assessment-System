package com.microcredit.creditapprovalengine.dto;

import com.microcredit.creditapprovalengine.enumpkg.ApprovalDecision;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * Response payload produced by the approval rule engine.
 */
public class ApprovalEvaluationResponse {

    private Long applicationId;
    private ApprovalDecision finalDecision;
    private RiskCategory riskCategory;
    private double calculatedScore;
    private List<RuleEvaluationResult> allRuleResults = new ArrayList<>();
    private String remarks;
    private java.time.LocalDateTime evaluatedAt;

    public ApprovalEvaluationResponse() {
    }

    public ApprovalEvaluationResponse(Long applicationId, ApprovalDecision finalDecision, RiskCategory riskCategory, double calculatedScore,
                                      List<RuleEvaluationResult> allRuleResults, String remarks, java.time.LocalDateTime evaluatedAt) {
        this.applicationId = applicationId;
        this.finalDecision = finalDecision;
        this.riskCategory = riskCategory;
        this.calculatedScore = calculatedScore;
        this.allRuleResults = allRuleResults;
        this.remarks = remarks;
        this.evaluatedAt = evaluatedAt;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public ApprovalDecision getFinalDecision() {
        return finalDecision;
    }

    public void setFinalDecision(ApprovalDecision finalDecision) {
        this.finalDecision = finalDecision;
    }

    public RiskCategory getRiskCategory() {
        return riskCategory;
    }

    public void setRiskCategory(RiskCategory riskCategory) {
        this.riskCategory = riskCategory;
    }

    public double getCalculatedScore() {
        return calculatedScore;
    }

    public void setCalculatedScore(double calculatedScore) {
        this.calculatedScore = calculatedScore;
    }

    public List<RuleEvaluationResult> getAllRuleResults() {
        return allRuleResults;
    }

    public void setAllRuleResults(List<RuleEvaluationResult> allRuleResults) {
        this.allRuleResults = allRuleResults;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public java.time.LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(java.time.LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    @Override
    public String toString() {
        return "ApprovalEvaluationResponse{" +
                "applicationId=" + applicationId +
                ", finalDecision=" + finalDecision +
                ", riskCategory=" + riskCategory +
                ", calculatedScore=" + calculatedScore +
                ", allRuleResults=" + allRuleResults +
                ", remarks='" + remarks + '\'' +
                ", evaluatedAt=" + evaluatedAt +
                '}';
    }
}

