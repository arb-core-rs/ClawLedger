package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "ai_tool_calls")
public class AiToolCall extends AuditableEntity {
    @Column(name = "ai_request_id", nullable = false)
    private UUID aiRequestId;
    @Column(name = "tool_name", nullable = false)
    private String toolName;
    @Column(name = "request_json", nullable = false, columnDefinition = "TEXT")
    private String requestJson;
    @Column(name = "response_json", columnDefinition = "TEXT")
    private String responseJson;
    @Column(nullable = false)
    private String status;
    @Column(name = "error_message")
    private String errorMessage;

    public UUID getAiRequestId() { return aiRequestId; }
    public void setAiRequestId(UUID aiRequestId) { this.aiRequestId = aiRequestId; }
    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }
    public String getRequestJson() { return requestJson; }
    public void setRequestJson(String requestJson) { this.requestJson = requestJson; }
    public String getResponseJson() { return responseJson; }
    public void setResponseJson(String responseJson) { this.responseJson = responseJson; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
