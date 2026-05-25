package com.microcredit.creditapprovalengine.service;

import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationRequest;
import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationResponse;
import com.microcredit.creditapprovalengine.enumpkg.ApprovalDecision;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApprovalRuleEngineTest {

    private final ApprovalRuleEngine engine = new ApprovalRuleEngine();

    @Test
    void shouldApproveStrongApplicant() {
        ApprovalEvaluationResponse response = engine.evaluateAllRules(new ApprovalEvaluationRequest(
                1L, 25000d, 10000d, 20000d, 800, 12, 0, 1, 35, 5, true, 50000d, 3000d));

        assertEquals(ApprovalDecision.APPROVE, response.getFinalDecision());
        assertEquals(RiskCategory.LOW, response.getRiskCategory());
    }

    @Test
    void shouldRejectWeakApplicant() {
        ApprovalEvaluationResponse response = engine.evaluateAllRules(new ApprovalEvaluationRequest(
                2L, 10000d, 8000d, 2000d, 400, 2, 3, 4, 18, 0, false, 10000d, 2000d));

        assertEquals(ApprovalDecision.REJECT, response.getFinalDecision());
        assertEquals(RiskCategory.HIGH, response.getRiskCategory());
    }

    @Test
    void shouldConditionallyApproveBorderlineApplicant() {
        ApprovalEvaluationResponse response = engine.evaluateAllRules(new ApprovalEvaluationRequest(
                3L, 18000d, 12000d, 5000d, 700, 8, 0, 2, 30, 3, true, 25000d, 3000d));

        assertEquals(ApprovalDecision.CONDITIONAL_APPROVE, response.getFinalDecision());
        assertEquals(RiskCategory.HIGH, response.getRiskCategory());
    }
}

