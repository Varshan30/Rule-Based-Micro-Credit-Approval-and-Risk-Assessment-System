package com.microcredit.creditapprovalengine.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialsDTO {
    private Double monthlyIncome;
    private Double monthlyExpenses;
    private Double assetsValue;
}

