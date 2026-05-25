package com.microcredit.creditapprovalengine.service;

import com.microcredit.creditapprovalengine.dto.LoanApplicationRequest;
import com.microcredit.creditapprovalengine.entity.ApplicantFinancials;
import com.microcredit.creditapprovalengine.entity.CreditHistory;
import org.springframework.stereotype.Service;

/**
 * Calculates a composite credit score from financials and history.
 */
@Service
public class ScoringEngine {

    /**
     * Legacy compatibility method used by older controller flows.
     */
    public int score(LoanApplicationRequest request) {
        int base = 500;
        if (request == null) {
            return base;
        }
        if (request.getIncome() != null) {
            base += Math.min(300, (int) (request.getIncome() / 1000));
        }
        if (request.getAge() != null && request.getAge() > 30) {
            base += 50;
        }
        return clamp(base);
    }

    /**
     * Calculate a credit score from financial and credit history data.
     */
    public int calculateCreditScore(ApplicantFinancials financials, CreditHistory history) {
        int score = 500;

        if (financials != null) {
            score += calculateIncomeScore(financials.getMonthlyIncome());
            score += Math.min(100, (int) Math.round(financials.getSavings() / 1000d));
            score += financials.isIncomeProof() ? 25 : -50;
            score += financials.getMonthlyExpenses() > 0d
                    ? Math.max(0, 50 - (int) Math.round((financials.getMonthlyExpenses() / Math.max(financials.getMonthlyIncome(), 1d)) * 50d))
                    : 25;
            score += financials.getCreditScore() / 10;
        }

        if (history != null) {
            score += calculateCreditHistoryScore(history.getCreditHistoryMonths());
            score += history.getNumberOfDefaults() == 0 ? 100 : calculateDefaultScore(history.getNumberOfDefaults());
            score -= Math.min(120, history.getExistingLoans() * 30);
        }

        return clamp(score);
    }

    private int calculateIncomeScore(double income) {
        if (income <= 0d) {
            return 0;
        }
        return Math.min(250, (int) Math.round(income / 100d));
    }

    private int calculateDefaultScore(int numberOfDefaults) {
        return -Math.min(300, numberOfDefaults * 100);
    }

    private int calculateCreditHistoryScore(int creditHistoryMonths) {
        if (creditHistoryMonths <= 0) {
            return 0;
        }
        return Math.min(200, creditHistoryMonths * 10);
    }

    private int clamp(int score) {
        return Math.max(0, Math.min(1000, score));
    }
}

