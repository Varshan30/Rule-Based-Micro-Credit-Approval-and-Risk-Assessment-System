package com.microcredit.creditapprovalengine.service;

import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationRequest;
import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationResponse;
import com.microcredit.creditapprovalengine.dto.ApprovalResultResponse;
import com.microcredit.creditapprovalengine.dto.LoanApplicationRequest;
import com.microcredit.creditapprovalengine.entity.ApplicantFinancials;
import com.microcredit.creditapprovalengine.entity.ApprovalResult;
import com.microcredit.creditapprovalengine.entity.CreditHistory;
import com.microcredit.creditapprovalengine.entity.LoanApplication;
import com.microcredit.creditapprovalengine.entity.User;
import com.microcredit.creditapprovalengine.exception.ApplicationNotFoundException;
import com.microcredit.creditapprovalengine.exception.InvalidApplicationException;
import com.microcredit.creditapprovalengine.repository.ApplicantFinancialsRepository;
import com.microcredit.creditapprovalengine.repository.ApprovalResultRepository;
import com.microcredit.creditapprovalengine.repository.CreditHistoryRepository;
import com.microcredit.creditapprovalengine.repository.LoanApplicationRepository;
import com.microcredit.creditapprovalengine.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Orchestrates the approval workflow: load data, evaluate rules, and persist the result.
 */
@Service
public class ApprovalService {

    private final ApprovalRuleEngine approvalRuleEngine;
    private final ApprovalResultRepository approvalResultRepository;
    private final UserRepository userRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final ApplicantFinancialsRepository applicantFinancialsRepository;
    private final CreditHistoryRepository creditHistoryRepository;

    public ApprovalService(ApprovalRuleEngine approvalRuleEngine,
                           ApprovalResultRepository approvalResultRepository,
                           UserRepository userRepository,
                           LoanApplicationRepository loanApplicationRepository,
                           ApplicantFinancialsRepository applicantFinancialsRepository,
                           CreditHistoryRepository creditHistoryRepository) {
        this.approvalRuleEngine = approvalRuleEngine;
        this.approvalResultRepository = approvalResultRepository;
        this.userRepository = userRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.applicantFinancialsRepository = applicantFinancialsRepository;
        this.creditHistoryRepository = creditHistoryRepository;
    }

    /**
     * Legacy compatibility method used by the existing controller.
     */
    public ApprovalResultResponse processApplication(LoanApplicationRequest request) {
        if (request == null || request.getUserId() == null) {
            throw new InvalidApplicationException("Legacy approval request is missing user id");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseGet(() -> {
                    User placeholder = new User();
                    placeholder.setId(request.getUserId());
                    return placeholder;
                });

        ApplicantFinancials financials = applicantFinancialsRepository.findFirstByUser_Id(request.getUserId())
                .orElse(null);
        CreditHistory history = creditHistoryRepository.findFirstByUser_Id(request.getUserId())
                .orElse(null);

        LoanApplication application = loanApplicationRepository.findFirstByUser_Id(request.getUserId())
                .orElseGet(() -> {
                    LoanApplication loanApplication = new LoanApplication();
                    loanApplication.setUser(user);
                    loanApplication.setLoanAmount(request.getAmount() != null ? request.getAmount() : 0d);
                    loanApplication.setLoanDuration(request.getTermMonths() != null ? request.getTermMonths() : 0);
                    loanApplication.setLoanPurpose("Micro credit request");
                    loanApplication.setApplicationDate(LocalDateTime.now());
                    loanApplication.setStatus("PENDING");
                    return loanApplication;
                });

        ApprovalEvaluationRequest evaluationRequest = buildEvaluationRequest(user, financials, history, application);
        ApprovalEvaluationResponse evaluationResponse = approvalRuleEngine.evaluateAllRules(evaluationRequest);

        ApprovalResultResponse response = new ApprovalResultResponse();
        response.setDecision(evaluationResponse.getFinalDecision().toString());
        response.setScore((int) Math.round(evaluationResponse.getCalculatedScore()));
        response.setRiskCategory(evaluationResponse.getRiskCategory().toString());
        response.setMessage(evaluationResponse.getRemarks());
        return response;
    }

    /**
     * Process a stored application end-to-end and persist the approval result.
     */
    @Transactional
    public ApprovalResult processLoanApplication(Long applicationId) {
        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Loan application not found: " + applicationId));

        Long userId = application.getUser() != null ? application.getUser().getId() : null;
        if (userId == null) {
            throw new InvalidApplicationException("Application is missing user reference: " + applicationId);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("User not found for application: " + applicationId));

        ApplicantFinancials financials = applicantFinancialsRepository.findFirstByUser_Id(user.getId())
                .orElseThrow(() -> new InvalidApplicationException("Applicant financials missing for user: " + user.getId()));

        CreditHistory history = creditHistoryRepository.findFirstByUser_Id(user.getId())
                .orElseThrow(() -> new InvalidApplicationException("Credit history missing for user: " + user.getId()));

        ApprovalEvaluationRequest evaluationRequest = buildEvaluationRequest(user, financials, history, application);
        ApprovalEvaluationResponse response = approvalRuleEngine.evaluateAllRules(evaluationRequest);

        ApprovalResult approvalResult = mapResponseToEntity(response, application);
        application.setStatus("EVALUATED");
        loanApplicationRepository.save(application);

        ApprovalResult savedResult = approvalResultRepository.save(approvalResult);
        savedResult.setAllRuleResults(response.getAllRuleResults());
        return savedResult;
    }

    /**
     * Map entity data into the rule-evaluation request DTO.
     */
    private ApprovalEvaluationRequest buildEvaluationRequest(User user, ApplicantFinancials financials, CreditHistory history, LoanApplication application) {
        double monthlyIncome = financials != null ? financials.getMonthlyIncome() : 0d;
        double monthlyExpenses = financials != null ? financials.getMonthlyExpenses() : 0d;
        double savings = financials != null ? financials.getSavings() : 0d;
        int creditScore = financials != null ? financials.getCreditScore() : 0;
        int creditHistoryMonths = history != null ? history.getCreditHistoryMonths() : 0;
        int numberOfDefaults = history != null ? history.getNumberOfDefaults() : 0;
        int existingLoans = history != null ? history.getExistingLoans() : 0;
        int age = user != null ? user.getAge() : 0;
        int workExperienceYears = Math.max(0, age - 20);
        boolean incomeProof = financials != null && financials.isIncomeProof();
        double loanAmount = application != null ? application.getLoanAmount() : 0d;
        double emi = application != null && application.getLoanDuration() > 0
                ? application.getLoanAmount() / application.getLoanDuration()
                : 0d;

        return new ApprovalEvaluationRequest(
                user != null ? user.getId() : null,
                monthlyIncome,
                monthlyExpenses,
                savings,
                creditScore,
                creditHistoryMonths,
                numberOfDefaults,
                existingLoans,
                age,
                workExperienceYears,
                incomeProof,
                loanAmount,
                emi
        );
    }

    /**
     * Convert the rule-engine response into a persistable approval result entity.
     */
    private ApprovalResult mapResponseToEntity(ApprovalEvaluationResponse response, LoanApplication application) {
        ApprovalResult approvalResult = new ApprovalResult();
        approvalResult.setApplication(application);
        approvalResult.setDecision(response.getFinalDecision());
        approvalResult.setRiskCategory(response.getRiskCategory());
        approvalResult.setScore(response.getCalculatedScore());
        approvalResult.setRemarks(response.getRemarks());
        approvalResult.setEvaluatedAt(LocalDateTime.now());
        approvalResult.setAllRuleResults(response.getAllRuleResults());
        return approvalResult;
    }
}

