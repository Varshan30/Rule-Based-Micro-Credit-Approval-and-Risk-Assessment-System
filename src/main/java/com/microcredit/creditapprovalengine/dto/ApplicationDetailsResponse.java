package com.microcredit.creditapprovalengine.dto;

import com.microcredit.creditapprovalengine.enumpkg.ApprovalDecision;
import com.microcredit.creditapprovalengine.enumpkg.RiskCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ApplicationDetailsResponse {

    private Long applicationId;
    private UserInfo user;
    private FinancialsInfo financials;
    private CreditHistoryInfo creditHistory;
    private LoanDetailsInfo loanDetails;
    private ApprovalResultInfo approvalResult;

    public ApplicationDetailsResponse() {
    }

    public ApplicationDetailsResponse(Long applicationId, UserInfo user, FinancialsInfo financials,
                                      CreditHistoryInfo creditHistory, LoanDetailsInfo loanDetails,
                                      ApprovalResultInfo approvalResult) {
        this.applicationId = applicationId;
        this.user = user;
        this.financials = financials;
        this.creditHistory = creditHistory;
        this.loanDetails = loanDetails;
        this.approvalResult = approvalResult;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public FinancialsInfo getFinancials() {
        return financials;
    }

    public void setFinancials(FinancialsInfo financials) {
        this.financials = financials;
    }

    public CreditHistoryInfo getCreditHistory() {
        return creditHistory;
    }

    public void setCreditHistory(CreditHistoryInfo creditHistory) {
        this.creditHistory = creditHistory;
    }

    public LoanDetailsInfo getLoanDetails() {
        return loanDetails;
    }

    public void setLoanDetails(LoanDetailsInfo loanDetails) {
        this.loanDetails = loanDetails;
    }

    public ApprovalResultInfo getApprovalResult() {
        return approvalResult;
    }

    public void setApprovalResult(ApprovalResultInfo approvalResult) {
        this.approvalResult = approvalResult;
    }

    @Override
    public String toString() {
        return "ApplicationDetailsResponse{" +
                "applicationId=" + applicationId +
                ", user=" + user +
                ", financials=" + financials +
                ", creditHistory=" + creditHistory +
                ", loanDetails=" + loanDetails +
                ", approvalResult=" + approvalResult +
                '}';
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private String firstName;
        private String lastName;
        private String email;
        private int age;
        private String address;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FinancialsInfo {
        private double monthlyIncome;
        private double monthlyExpenses;
        private double savings;
        private int creditScore;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditHistoryInfo {
        private int creditHistoryMonths;
        private int numberOfDefaults;
        private int existingLoans;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanDetailsInfo {
        private double loanAmount;
        private int loanDuration;
        private String loanPurpose;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApprovalResultInfo {
        private ApprovalDecision decision;
        private RiskCategory riskCategory;
        private double score;
    }
}

