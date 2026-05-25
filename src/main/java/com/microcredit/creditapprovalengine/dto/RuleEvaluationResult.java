package com.microcredit.creditapprovalengine.dto;

/**
 * Represents the result of a single rule evaluation.
 */
public class RuleEvaluationResult {

    private String ruleName;
    private boolean passed;
    private String reason;
    private double score;

    public RuleEvaluationResult() {
    }

    public RuleEvaluationResult(String ruleName, boolean passed, String reason, double score) {
        this.ruleName = ruleName;
        this.passed = passed;
        this.reason = reason;
        this.score = score;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "RuleEvaluationResult{" +
                "ruleName='" + ruleName + '\'' +
                ", passed=" + passed +
                ", reason='" + reason + '\'' +
                ", score=" + score +
                '}';
    }
}

