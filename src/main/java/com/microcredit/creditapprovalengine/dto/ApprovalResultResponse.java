package com.microcredit.creditapprovalengine.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalResultResponse {
    private String decision;
    private Integer score;
    private String riskCategory;
    private String message;
}

