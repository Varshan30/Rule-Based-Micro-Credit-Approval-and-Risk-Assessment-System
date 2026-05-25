package com.microcredit.creditapprovalengine.controller;

import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationRequest;
import com.microcredit.creditapprovalengine.dto.ApprovalEvaluationResponse;
import com.microcredit.creditapprovalengine.dto.ApplicationDetailsResponse;
import com.microcredit.creditapprovalengine.dto.ApplicationStatusResponse;
import com.microcredit.creditapprovalengine.dto.SubmitApplicationResponse;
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
import com.microcredit.creditapprovalengine.service.ApprovalService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequestMapping("/api/applications")
public class ApplicationController {

    private static final Logger log = LoggerFactory.getLogger(ApplicationController.class);

    private final ApprovalService approvalService;
    private final LoanApplicationRepository loanApplicationRepository;
    private final UserRepository userRepository;
    private final ApplicantFinancialsRepository applicantFinancialsRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final ApprovalResultRepository approvalResultRepository;

    public ApplicationController(ApprovalService approvalService,
                                 LoanApplicationRepository loanApplicationRepository,
                                 UserRepository userRepository,
                                 ApplicantFinancialsRepository applicantFinancialsRepository,
                                 CreditHistoryRepository creditHistoryRepository,
                                 ApprovalResultRepository approvalResultRepository) {
        this.approvalService = approvalService;
        this.loanApplicationRepository = loanApplicationRepository;
        this.userRepository = userRepository;
        this.applicantFinancialsRepository = applicantFinancialsRepository;
        this.creditHistoryRepository = creditHistoryRepository;
        this.approvalResultRepository = approvalResultRepository;
    }

    /**
     * Submit a new loan application and persist the related records.
     */
    @PostMapping("/submit")
    public ResponseEntity<?> submitApplication(@Valid @RequestBody ApprovalEvaluationRequest request) {
        validateSubmitRequest(request);

        try {
            User user = new User();
            user.setFirstName("Applicant");
            user.setLastName(String.valueOf(request.getUserId()));
            user.setEmail("user" + request.getUserId() + "@example.com");
            user.setPhoneNumber("0000000000");
            user.setAge(request.getAge());
            user.setAddress("Provided during application submission");
            user = userRepository.save(user);

            ApplicantFinancials financials = new ApplicantFinancials();
            financials.setUser(user);
            financials.setMonthlyIncome(request.getMonthlyIncome());
            financials.setMonthlyExpenses(request.getMonthlyExpenses());
            financials.setSavings(request.getSavings());
            financials.setCreditScore(request.getCreditScore());
            financials.setIncomeProof(Boolean.TRUE.equals(request.getIncomeProof()));
            applicantFinancialsRepository.save(financials);

            CreditHistory history = new CreditHistory();
            history.setUser(user);
            history.setCreditHistoryMonths(request.getCreditHistoryMonths());
            history.setNumberOfDefaults(request.getNumberOfDefaults());
            history.setExistingLoans(request.getExistingLoans());
            creditHistoryRepository.save(history);

            LoanApplication application = new LoanApplication();
            application.setUser(user);
            application.setLoanAmount(request.getLoanAmount());
            application.setLoanDuration(request.getEmi() > 0 ? Math.max(1, (int) Math.round(request.getLoanAmount() / request.getEmi())) : 1);
            application.setLoanPurpose("Micro credit request");
            application.setApplicationDate(LocalDateTime.now());
            application.setStatus("PENDING");
            application = loanApplicationRepository.save(application);

            SubmitApplicationResponse response = new SubmitApplicationResponse(
                    application.getId(),
                    application.getStatus(),
                    "Application submitted successfully",
                    application.getCreatedAt()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception ex) {
            log.error("Failed to submit application", ex);
            throw new IllegalArgumentException("Failed to submit application: " + ex.getMessage());
        }
    }

    /**
     * Evaluate an existing loan application.
     */
    @PostMapping("/{id}/evaluate")
    public ResponseEntity<?> evaluateApplication(@PathVariable Long id) {
        LoanApplication application = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Loan application not found: " + id));

        Long userId = application.getUser() != null ? application.getUser().getId() : null;
        if (userId == null) {
            throw new InvalidApplicationException("Loan application is missing a user reference");
        }

        userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("User not found for application: " + id));

        applicantFinancialsRepository.findFirstByUser_Id(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("Applicant financials not found for user: " + userId));
        creditHistoryRepository.findFirstByUser_Id(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("Credit history not found for user: " + userId));

        ApprovalResult approvalResult = approvalService.processLoanApplication(id);

        ApprovalEvaluationResponse response = new ApprovalEvaluationResponse();
        response.setApplicationId(id);
        response.setFinalDecision(approvalResult.getDecision());
        response.setRiskCategory(approvalResult.getRiskCategory());
        response.setCalculatedScore(approvalResult.getScore());
        response.setAllRuleResults(approvalResult.getAllRuleResults());
        response.setRemarks(approvalResult.getRemarks());
        response.setEvaluatedAt(approvalResult.getEvaluatedAt());
        return ResponseEntity.ok(response);
    }

    /**
     * Get the current status of an application.
     */
    @GetMapping("/{id}/status")
    public ResponseEntity<?> getApplicationStatus(@PathVariable Long id) {
        LoanApplication application = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Loan application not found: " + id));

        ApprovalResult approvalResult = approvalResultRepository.findFirstByApplication_Id(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Approval result not found for application: " + id));

        ApplicationStatusResponse response = new ApplicationStatusResponse(
                application.getId(),
                application.getStatus(),
                approvalResult.getDecision(),
                approvalResult.getRiskCategory(),
                approvalResult.getScore(),
                approvalResult.getEvaluatedAt()
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Get full application details.
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<?> getApplicationDetails(@PathVariable Long id) {
        LoanApplication application = loanApplicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Loan application not found: " + id));

        Long userId = application.getUser() != null ? application.getUser().getId() : null;
        if (userId == null) {
            throw new InvalidApplicationException("Loan application is missing a user reference");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("User not found for application: " + id));
        ApplicantFinancials financials = applicantFinancialsRepository.findFirstByUser_Id(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("Applicant financials not found for user: " + userId));
        CreditHistory history = creditHistoryRepository.findFirstByUser_Id(userId)
                .orElseThrow(() -> new ApplicationNotFoundException("Credit history not found for user: " + userId));

        ApprovalResult approvalResult = approvalResultRepository.findFirstByApplication_Id(id).orElse(null);

        ApplicationDetailsResponse response = new ApplicationDetailsResponse();
        response.setApplicationId(id);
        response.setUser(new ApplicationDetailsResponse.UserInfo(
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getAge(),
                user.getAddress()
        ));
        response.setFinancials(new ApplicationDetailsResponse.FinancialsInfo(
                financials.getMonthlyIncome(),
                financials.getMonthlyExpenses(),
                financials.getSavings(),
                financials.getCreditScore()
        ));
        response.setCreditHistory(new ApplicationDetailsResponse.CreditHistoryInfo(
                history.getCreditHistoryMonths(),
                history.getNumberOfDefaults(),
                history.getExistingLoans()
        ));
        response.setLoanDetails(new ApplicationDetailsResponse.LoanDetailsInfo(
                application.getLoanAmount(),
                application.getLoanDuration(),
                application.getLoanPurpose()
        ));
        if (approvalResult != null) {
            response.setApprovalResult(new ApplicationDetailsResponse.ApprovalResultInfo(
                    approvalResult.getDecision(),
                    approvalResult.getRiskCategory(),
                    approvalResult.getScore()
            ));
        }

        return ResponseEntity.ok(response);
    }

    private void validateSubmitRequest(ApprovalEvaluationRequest request) {
        if (request == null
                || request.getUserId() == null
                || request.getMonthlyIncome() == null
                || request.getMonthlyExpenses() == null
                || request.getSavings() == null
                || request.getCreditScore() == null
                || request.getCreditHistoryMonths() == null
                || request.getNumberOfDefaults() == null
                || request.getExistingLoans() == null
                || request.getAge() == null
                || request.getWorkExperienceYears() == null
                || request.getIncomeProof() == null
                || request.getLoanAmount() == null
                || request.getEmi() == null) {
            throw new IllegalArgumentException("All fields are required for loan submission");
        }
    }
}

