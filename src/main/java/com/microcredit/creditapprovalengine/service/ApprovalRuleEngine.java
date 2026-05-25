package com.microcredit.creditapprovalengine.service;

import com.microcredit.creditapprovalengine.constants.ApprovalConstants;
import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationRequest;
import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationResponse;
import com.microcredit.creditapprovalengine.dto.RuleEvaluationResult;
import com.microcredit.creditapprovalengine.enumpkg.ApprovalDecision;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Core rule engine that evaluates all credit approval rules and produces a final decision.
 */
@Service
public class ApprovalRuleEngine {

    private static final Logger log = LoggerFactory.getLogger(ApprovalRuleEngine.class);
    private static final DecimalFormat INTEGER_FORMAT = new DecimalFormat("#,##0");

    private static final String RULE_MINIMUM_INCOME = "Minimum Income";
    private static final String RULE_DTI = "Debt-to-Income Ratio";
    private static final String RULE_EXISTING_LOANS = "Existing Loans";
    private static final String RULE_DEFAULT_HISTORY = "Default History";
    private static final String RULE_CREDIT_HISTORY = "Credit History";
    private static final String RULE_SAVINGS = "Savings";
    private static final String RULE_EMPLOYMENT = "Employment Stability";
    private static final String RULE_EMI = "EMI Affordability";
    private static final String RULE_AGE = "Age";
    private static final String RULE_CREDIT_SCORE = "Credit Score";
    private static final String RULE_FRAUD = "Fraud Detection";

    /**
     * Evaluate all approval rules and derive the overall decision.
     */
    public ApprovalEvaluationResponse evaluateAllRules(ApprovalEvaluationRequest request) {
        if (request == null) {
            ApprovalEvaluationResponse emptyResponse = new ApprovalEvaluationResponse();
            emptyResponse.setFinalDecision(ApprovalDecision.REJECT);
            emptyResponse.setRiskCategory(RiskCategory.HIGH);
            emptyResponse.setCalculatedScore(0d);
            emptyResponse.setAllRuleResults(new ArrayList<>());
            emptyResponse.setRemarks("Request is null");
            return emptyResponse;
        }

        List<RuleEvaluationResult> ruleResults = new ArrayList<>();
        ruleResults.add(evaluateMinimumIncomeRule(safeDouble(request.getMonthlyIncome())));
        ruleResults.add(evaluateDTIRule(safeDouble(request.getMonthlyIncome()), safeDouble(request.getMonthlyExpenses())));
        ruleResults.add(evaluateExistingLoanRule(safeInt(request.getExistingLoans())));
        ruleResults.add(evaluateDefaultHistoryRule(safeInt(request.getNumberOfDefaults())));
        ruleResults.add(evaluateCreditHistoryRule(safeInt(request.getCreditHistoryMonths())));
        ruleResults.add(evaluateSavingsRule(safeDouble(request.getSavings())));
        ruleResults.add(evaluateEmploymentStabilityRule(safeInt(request.getWorkExperienceYears())));
        ruleResults.add(evaluateEMIAffordabilityRule(safeDouble(request.getMonthlyIncome()), safeDouble(request.getMonthlyExpenses()), safeDouble(request.getEmi())));
        ruleResults.add(evaluateAgeRule(safeInt(request.getAge())));
        ruleResults.add(evaluateCreditScoreRule(safeInt(request.getCreditScore())));
        ruleResults.add(evaluateFraudDetectionRule(Boolean.TRUE.equals(request.getIncomeProof())));

        ApprovalDecision finalDecision = calculateFinalDecision(ruleResults);
        RiskCategory riskCategory = calculateRiskCategory(finalDecision, ruleResults);
        double weightedScore = calculateWeightedScore(ruleResults);

        // Post-process rejects into conditional approvals/high risk when the credit score supports it.
        if (finalDecision == ApprovalDecision.REJECT) {
            int failedRules = countFailedRules(ruleResults);
            double creditScoreContribution = getRuleScore(ruleResults, RULE_CREDIT_SCORE);
            if (creditScoreContribution >= 75d && failedRules <= 3) {
                finalDecision = ApprovalDecision.CONDITIONAL_APPROVE;
            } else if (creditScoreContribution >= 50d || failedRules <= 2) {
                finalDecision = ApprovalDecision.HIGH_RISK;
            }
            riskCategory = calculateRiskCategory(finalDecision, ruleResults);
        }

        String remarks = buildRemarks(finalDecision, riskCategory, weightedScore);
        ApprovalEvaluationResponse response = new ApprovalEvaluationResponse(null, finalDecision, riskCategory, weightedScore, ruleResults, remarks, java.time.LocalDateTime.now());
        log.info("Evaluation completed: {}", response);
        return response;
    }

    /**
     * Rule: minimum monthly income should be at least the configured threshold.
     */
    private RuleEvaluationResult evaluateMinimumIncomeRule(double income) {
        boolean passed = income >= ApprovalConstants.MINIMUM_INCOME;
        String reason = passed
                ? String.format(Locale.US, "Income ₹%s exceeds minimum ₹%s ✓", formatMoney(income), formatMoney(ApprovalConstants.MINIMUM_INCOME))
                : String.format(Locale.US, "Income ₹%s is below minimum ₹%s ✗", formatMoney(income), formatMoney(ApprovalConstants.MINIMUM_INCOME));
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_MINIMUM_INCOME, passed, reason, passed ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: debt-to-income ratio should not exceed the configured maximum.
     */
    private RuleEvaluationResult evaluateDTIRule(double income, double expenses) {
        if (income <= 0d) {
            RuleEvaluationResult result = new RuleEvaluationResult(RULE_DTI, false, "Income is zero or missing, DTI cannot be calculated ✗", 0d);
            log.debug("{}", result);
            return result;
        }

        double dti = (expenses / income) * 100d;
        boolean passed = dti <= ApprovalConstants.MAXIMUM_DTI;
        String reason = passed
                ? String.format(Locale.US, "DTI %.0f%% is within limit of %.0f%% ✓", dti, ApprovalConstants.MAXIMUM_DTI)
                : String.format(Locale.US, "DTI %.0f%% exceeds limit of %.0f%% ✗", dti, ApprovalConstants.MAXIMUM_DTI);
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_DTI, passed, reason, passed ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: existing loans should be within the acceptable limit.
     */
    private RuleEvaluationResult evaluateExistingLoanRule(int existingLoans) {
        boolean passed = existingLoans <= ApprovalConstants.MAXIMUM_EXISTING_LOANS;
        String reason = passed
                ? String.format(Locale.US, "Existing loans: %d (within limit) ✓", existingLoans)
                : String.format(Locale.US, "Existing loans: %d exceed limit of %d ✗", existingLoans, ApprovalConstants.MAXIMUM_EXISTING_LOANS);
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_EXISTING_LOANS, passed, reason, passed ? 100d : 50d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: no defaults are allowed.
     */
    private RuleEvaluationResult evaluateDefaultHistoryRule(int defaults) {
        boolean passed = defaults == 0;
        String reason = passed
                ? "No default history ✓"
                : String.format(Locale.US, "Has %d defaults ✗", defaults);
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_DEFAULT_HISTORY, passed, reason, passed ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: minimum credit history months should be met.
     */
    private RuleEvaluationResult evaluateCreditHistoryRule(int creditHistoryMonths) {
        boolean passed = creditHistoryMonths >= ApprovalConstants.MINIMUM_CREDIT_HISTORY_MONTHS;
        String reason = passed
                ? String.format(Locale.US, "Credit history: %d months (meets %d month requirement) ✓", creditHistoryMonths, ApprovalConstants.MINIMUM_CREDIT_HISTORY_MONTHS)
                : String.format(Locale.US, "Credit history: %d months is below %d month requirement ✗", creditHistoryMonths, ApprovalConstants.MINIMUM_CREDIT_HISTORY_MONTHS);
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_CREDIT_HISTORY, passed, reason, passed ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: savings should be above the configured minimum.
     */
    private RuleEvaluationResult evaluateSavingsRule(double savings) {
        boolean passed = savings >= ApprovalConstants.MINIMUM_SAVINGS;
        String reason = passed
                ? String.format(Locale.US, "Savings ₹%s exceeds minimum ₹%s ✓", formatMoney(savings), formatMoney(ApprovalConstants.MINIMUM_SAVINGS))
                : String.format(Locale.US, "Savings ₹%s is below minimum ₹%s ✗", formatMoney(savings), formatMoney(ApprovalConstants.MINIMUM_SAVINGS));
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_SAVINGS, passed, reason, passed ? 100d : 50d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: work experience should meet the minimum threshold.
     */
    private RuleEvaluationResult evaluateEmploymentStabilityRule(int workExperienceYears) {
        boolean passed = workExperienceYears >= ApprovalConstants.MINIMUM_WORK_EXPERIENCE_YEARS;
        String reason = passed
                ? String.format(Locale.US, "Work experience: %d years (meets %d year requirement) ✓", workExperienceYears, ApprovalConstants.MINIMUM_WORK_EXPERIENCE_YEARS)
                : String.format(Locale.US, "Work experience: %d years is below %d year requirement ✗", workExperienceYears, ApprovalConstants.MINIMUM_WORK_EXPERIENCE_YEARS);
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_EMPLOYMENT, passed, reason, passed ? 100d : 50d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: remaining income after expenses should cover the EMI.
     */
    private RuleEvaluationResult evaluateEMIAffordabilityRule(double income, double expenses, double emi) {
        double remainingIncome = Math.max(0d, income - expenses);
        boolean passed = remainingIncome >= emi;
        String reason = passed
                ? String.format(Locale.US, "Remaining income ₹%s can afford EMI ₹%s ✓", formatMoney(remainingIncome), formatMoney(emi))
                : String.format(Locale.US, "Remaining income ₹%s cannot afford EMI ₹%s ✗", formatMoney(remainingIncome), formatMoney(emi));
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_EMI, passed, reason, passed ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: applicant age should be within the acceptable range.
     */
    private RuleEvaluationResult evaluateAgeRule(int age) {
        boolean passed = age >= ApprovalConstants.MINIMUM_AGE && age <= ApprovalConstants.MAXIMUM_AGE;
        String reason = passed
                ? String.format(Locale.US, "Age %d is within acceptable range (%d-%d) ✓", age, ApprovalConstants.MINIMUM_AGE, ApprovalConstants.MAXIMUM_AGE)
                : String.format(Locale.US, "Age %d is outside acceptable range (%d-%d) ✗", age, ApprovalConstants.MINIMUM_AGE, ApprovalConstants.MAXIMUM_AGE);
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_AGE, passed, reason, passed ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: credit score drives approval strength and conditional approvals.
     */
    private RuleEvaluationResult evaluateCreditScoreRule(int creditScore) {
        double scoreContribution;
        boolean passed;
        String reason;
        if (creditScore >= ApprovalConstants.MINIMUM_CREDIT_SCORE_APPROVE) {
            passed = true;
            scoreContribution = 100d;
            reason = String.format(Locale.US, "Credit score %d is excellent ✓", creditScore);
        } else if (creditScore >= ApprovalConstants.MINIMUM_CREDIT_SCORE_CONDITIONAL) {
            passed = false;
            scoreContribution = 75d;
            reason = String.format(Locale.US, "Credit score %d supports conditional approval ⚠", creditScore);
        } else if (creditScore >= ApprovalConstants.MINIMUM_CREDIT_SCORE_HIGH_RISK) {
            passed = false;
            scoreContribution = 50d;
            reason = String.format(Locale.US, "Credit score %d is borderline high risk ⚠", creditScore);
        } else {
            passed = false;
            scoreContribution = 0d;
            reason = String.format(Locale.US, "Credit score %d is too low ✗", creditScore);
        }

        RuleEvaluationResult result = new RuleEvaluationResult(RULE_CREDIT_SCORE, passed, reason, scoreContribution);
        log.debug("{}", result);
        return result;
    }

    /**
     * Rule: income proof should be verified.
     */
    private RuleEvaluationResult evaluateFraudDetectionRule(boolean incomeProof) {
        String reason = incomeProof ? "Income proof verified ✓" : "Income proof missing ✗";
        RuleEvaluationResult result = new RuleEvaluationResult(RULE_FRAUD, incomeProof, reason, incomeProof ? 100d : 0d);
        log.debug("{}", result);
        return result;
    }

    /**
     * Calculate the final decision from the evaluated rules.
     */
    private ApprovalDecision calculateFinalDecision(List<RuleEvaluationResult> results) {
        boolean corePass = isPassed(results, RULE_MINIMUM_INCOME)
                && isPassed(results, RULE_DTI)
                && isPassed(results, RULE_DEFAULT_HISTORY)
                && isPassed(results, RULE_CREDIT_HISTORY)
                && isPassed(results, RULE_EXISTING_LOANS)
                && isPassed(results, RULE_FRAUD);

        if (corePass) {
            return ApprovalDecision.APPROVE;
        }

        int failedRules = countFailedRules(results);
        double creditScoreContribution = getRuleScore(results, RULE_CREDIT_SCORE);

        if (creditScoreContribution >= 75d && failedRules <= 3) {
            return ApprovalDecision.CONDITIONAL_APPROVE;
        }

        if (creditScoreContribution >= 50d || failedRules <= 2) {
            return ApprovalDecision.HIGH_RISK;
        }

        return ApprovalDecision.REJECT;
    }

    /**
     * Determine overall risk category based on decision and failed rules.
     */
    private RiskCategory calculateRiskCategory(ApprovalDecision decision, List<RuleEvaluationResult> results) {
        if (decision == ApprovalDecision.APPROVE) {
            return RiskCategory.LOW;
        }
        if (decision == ApprovalDecision.REJECT) {
            return RiskCategory.HIGH;
        }

        return countFailedRules(results) <= 2 ? RiskCategory.MEDIUM : RiskCategory.HIGH;
    }

    /**
     * Calculate a weighted score on a 0-1000 scale.
     */
    private double calculateWeightedScore(List<RuleEvaluationResult> results) {
        if (results == null || results.isEmpty()) {
            return 0d;
        }

        double averageScore = results.stream().mapToDouble(RuleEvaluationResult::getScore).average().orElse(0d);
        double weightedScore = averageScore * 10d;
        double creditScoreContribution = getRuleScore(results, RULE_CREDIT_SCORE);
        if (creditScoreContribution > 0d) {
            weightedScore += creditScoreContribution * 2d;
        }
        return Math.min(1000d, weightedScore);
    }

    private boolean isPassed(List<RuleEvaluationResult> results, String ruleName) {
        return findRule(results, ruleName).map(RuleEvaluationResult::isPassed).orElse(false);
    }

    private double getRuleScore(List<RuleEvaluationResult> results, String ruleName) {
        return findRule(results, ruleName).map(RuleEvaluationResult::getScore).orElse(0d);
    }

    private java.util.Optional<RuleEvaluationResult> findRule(List<RuleEvaluationResult> results, String ruleName) {
        if (results == null) {
            return java.util.Optional.empty();
        }
        return results.stream().filter(result -> ruleName.equals(result.getRuleName())).findFirst();
    }

    private int countFailedRules(List<RuleEvaluationResult> results) {
        if (results == null) {
            return 0;
        }
        return (int) results.stream().filter(result -> !result.isPassed()).count();
    }

    private double safeDouble(Double value) {
        return value == null ? 0d : value;
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private String formatMoney(double value) {
        return INTEGER_FORMAT.format(Math.round(value));
    }

    private String buildRemarks(ApprovalDecision decision, RiskCategory riskCategory, double weightedScore) {
        return String.format(Locale.US, "Decision=%s, Risk=%s, Score=%.2f", decision, riskCategory, weightedScore);
    }
}

