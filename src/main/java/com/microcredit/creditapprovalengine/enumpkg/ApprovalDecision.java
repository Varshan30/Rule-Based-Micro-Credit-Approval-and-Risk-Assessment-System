package com.microcredit.creditapprovalengine.enumpkg;

public enum ApprovalDecision {
    APPROVE,
    CONDITIONAL_APPROVE,
    HIGH_RISK,
    REJECT;

    @Override
    public String toString() {
        return name();
    }
}

