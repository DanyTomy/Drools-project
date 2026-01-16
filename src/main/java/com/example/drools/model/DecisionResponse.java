package com.example.drools.model;

import java.time.LocalDateTime;
import java.util.Map;

public class DecisionResponse {
    private boolean approved;
    private String reason;
    private String decisionType;
    private LocalDateTime timestamp;
    private Map<String, Object> additionalData;
    private Object processedData;

    public DecisionResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public DecisionResponse(boolean approved, String reason, String decisionType) {
        this();
        this.approved = approved;
        this.reason = reason;
        this.decisionType = decisionType;
    }

    // Getters and Setters
    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDecisionType() {
        return decisionType;
    }

    public void setDecisionType(String decisionType) {
        this.decisionType = decisionType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getAdditionalData() {
        return additionalData;
    }

    public void setAdditionalData(Map<String, Object> additionalData) {
        this.additionalData = additionalData;
    }

    public Object getProcessedData() {
        return processedData;
    }

    public void setProcessedData(Object processedData) {
        this.processedData = processedData;
    }

    @Override
    public String toString() {
        return "DecisionResponse{" +
                "approved=" + approved +
                ", reason='" + reason + '\'' +
                ", decisionType='" + decisionType + '\'' +
                ", timestamp=" + timestamp +
                ", additionalData=" + additionalData +
                ", processedData=" + processedData +
                '}';
    }
}