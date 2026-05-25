package com.microcredit.creditapprovalengine.dto;

import java.time.LocalDateTime;

public class SubmitApplicationResponse {
    private Long applicationId;
    private String status;
    private String message;
    private LocalDateTime createdAt;

    public SubmitApplicationResponse() {
    }

    public SubmitApplicationResponse(Long applicationId, String status, String message, LocalDateTime createdAt) {
        this.applicationId = applicationId;
        this.status = status;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "SubmitApplicationResponse{" +
                "applicationId=" + applicationId +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}

