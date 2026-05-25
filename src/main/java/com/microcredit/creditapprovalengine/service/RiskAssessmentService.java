package com.microcredit.creditapprovalengine.service;

import com.microcredit.creditapprovalengine.dto.LoanApplicationRequest;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;
import org.springframework.stereotype.Service;

@Service
public class RiskAssessmentService {

    public RiskCategory assessRisk(LoanApplicationRequest request, int score) {
        if (score > 700) return RiskCategory.LOW;
        if (score > 600) return RiskCategory.MEDIUM;
        return RiskCategory.HIGH;
    }
}

