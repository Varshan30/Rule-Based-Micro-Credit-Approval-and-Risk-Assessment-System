package com.microcredit.creditapprovalengine.enumpkg;

public enum RiskCategory {
    LOW,
    MEDIUM,
    HIGH;

    @Override
    public String toString() {
        return name();
    }
}

