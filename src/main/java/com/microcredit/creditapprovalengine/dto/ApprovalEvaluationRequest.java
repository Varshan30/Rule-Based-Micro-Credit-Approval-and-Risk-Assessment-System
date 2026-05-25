package com.microcredit.creditapprovalengine.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Input payload for the credit approval rule engine.
 */
public class ApprovalEvaluationRequest {

    @NotNull
    private Long userId;

    @NotNull
    @PositiveOrZero
    private Double monthlyIncome;

    @NotNull
    @PositiveOrZero
    private Double monthlyExpenses;

    @NotNull
    @PositiveOrZero
    private Double savings;

    @NotNull
    @Min(0)
    @Max(1000)
    private Integer creditScore;

    @NotNull
    @PositiveOrZero
    private Integer creditHistoryMonths;

    @NotNull
    @PositiveOrZero
    private Integer numberOfDefaults;

    @NotNull
    @PositiveOrZero
    private Integer existingLoans;

    @NotNull
    @Min(0)
    private Integer age;

    @NotNull
    @PositiveOrZero
    private Integer workExperienceYears;

    @NotNull
    private Boolean incomeProof;

    @NotNull
    @Positive
    private Double loanAmount;

    @NotNull
    @PositiveOrZero
    private Double emi;

    public ApprovalEvaluationRequest() {
    }

    public ApprovalEvaluationRequest(Long userId, Double monthlyIncome, Double monthlyExpenses, Double savings,
                                     Integer creditScore, Integer creditHistoryMonths, Integer numberOfDefaults,
                                     Integer existingLoans, Integer age, Integer workExperienceYears,
                                     Boolean incomeProof, Double loanAmount, Double emi) {
        this.userId = userId;
        this.monthlyIncome = monthlyIncome;
        this.monthlyExpenses = monthlyExpenses;
        this.savings = savings;
        this.creditScore = creditScore;
        this.creditHistoryMonths = creditHistoryMonths;
        this.numberOfDefaults = numberOfDefaults;
        this.existingLoans = existingLoans;
        this.age = age;
        this.workExperienceYears = workExperienceYears;
        this.incomeProof = incomeProof;
        this.loanAmount = loanAmount;
        this.emi = emi;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(Double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public Double getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public void setMonthlyExpenses(Double monthlyExpenses) {
        this.monthlyExpenses = monthlyExpenses;
    }

    public Double getSavings() {
        return savings;
    }

    public void setSavings(Double savings) {
        this.savings = savings;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public Integer getCreditHistoryMonths() {
        return creditHistoryMonths;
    }

    public void setCreditHistoryMonths(Integer creditHistoryMonths) {
        this.creditHistoryMonths = creditHistoryMonths;
    }

    public Integer getNumberOfDefaults() {
        return numberOfDefaults;
    }

    public void setNumberOfDefaults(Integer numberOfDefaults) {
        this.numberOfDefaults = numberOfDefaults;
    }

    public Integer getExistingLoans() {
        return existingLoans;
    }

    public void setExistingLoans(Integer existingLoans) {
        this.existingLoans = existingLoans;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getWorkExperienceYears() {
        return workExperienceYears;
    }

    public void setWorkExperienceYears(Integer workExperienceYears) {
        this.workExperienceYears = workExperienceYears;
    }

    public Boolean getIncomeProof() {
        return incomeProof;
    }

    public void setIncomeProof(Boolean incomeProof) {
        this.incomeProof = incomeProof;
    }

    public Double getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(Double loanAmount) {
        this.loanAmount = loanAmount;
    }

    public Double getEmi() {
        return emi;
    }

    public void setEmi(Double emi) {
        this.emi = emi;
    }

    @Override
    public String toString() {
        return "ApprovalEvaluationRequest{" +
                "userId=" + userId +
                ", monthlyIncome=" + monthlyIncome +
                ", monthlyExpenses=" + monthlyExpenses +
                ", savings=" + savings +
                ", creditScore=" + creditScore +
                ", creditHistoryMonths=" + creditHistoryMonths +
                ", numberOfDefaults=" + numberOfDefaults +
                ", existingLoans=" + existingLoans +
                ", age=" + age +
                ", workExperienceYears=" + workExperienceYears +
                ", incomeProof=" + incomeProof +
                ", loanAmount=" + loanAmount +
                ", emi=" + emi +
                '}';
    }
}

