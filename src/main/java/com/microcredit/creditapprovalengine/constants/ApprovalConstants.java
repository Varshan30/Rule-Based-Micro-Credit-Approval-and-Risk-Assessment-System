package com.microcredit.creditapprovalengine.constants;

/**
 * Central place for approval rule thresholds.
 */
public final class ApprovalConstants {

    private ApprovalConstants() {
    }

    public static final double MINIMUM_INCOME = 15000.0;
    public static final double MAXIMUM_DTI = 45.0;
    public static final int MAXIMUM_EXISTING_LOANS = 2;
    public static final int MINIMUM_CREDIT_HISTORY_MONTHS = 6;
    public static final double MINIMUM_SAVINGS = 10000.0;
    public static final int MINIMUM_WORK_EXPERIENCE_YEARS = 1;
    public static final int MINIMUM_AGE = 21;
    public static final int MAXIMUM_AGE = 60;
    public static final int MINIMUM_CREDIT_SCORE_APPROVE = 750;
    public static final int MINIMUM_CREDIT_SCORE_CONDITIONAL = 650;
    public static final int MINIMUM_CREDIT_SCORE_HIGH_RISK = 500;
}

