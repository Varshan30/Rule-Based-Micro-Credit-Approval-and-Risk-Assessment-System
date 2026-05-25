package com.microcredit.creditapprovalengine.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplicationRequest {
    private Long userId;
    private Double amount;
    private Integer termMonths;
    private Integer age;
    private Double income;
}

