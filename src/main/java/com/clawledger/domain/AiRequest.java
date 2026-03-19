package com.clawledger.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ai_requests")
public class AiRequest extends AuditableEntity {
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "ledger_id")
    private UUID ledgerId;
    @Column(nullable = false)
    private String provider;
    @Column(nullable = false)
    private String model;
    @Column(nullable = false)
    private String scene;
    @Column(name = "input_text", nullable = false, columnDefinition = "TEXT")
    private String inputText;
    @Column(name = "output_text", columnDefinition = "TEXT")
    private String outputText;
    @Column(nullable = false)
    private String status;
    @Column(name = "token_in")
    private Integer tokenIn;
    @Column(name = "token_out")
    private Integer tokenOut;
    @Column(name = "cost_amount")
    private BigDecimal costAmount;
    private String currency;

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getLedgerId() { return ledgerId; }
    public void setLedgerId(UUID ledgerId) { this.ledgerId = ledgerId; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getScene() { return scene; }
    public void setScene(String scene) { this.scene = scene; }
    public String getInputText() { return inputText; }
    public void setInputText(String inputText) { this.inputText = inputText; }
    public String getOutputText() { return outputText; }
    public void setOutputText(String outputText) { this.outputText = outputText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getTokenIn() { return tokenIn; }
    public void setTokenIn(Integer tokenIn) { this.tokenIn = tokenIn; }
    public Integer getTokenOut() { return tokenOut; }
    public void setTokenOut(Integer tokenOut) { this.tokenOut = tokenOut; }
    public BigDecimal getCostAmount() { return costAmount; }
    public void setCostAmount(BigDecimal costAmount) { this.costAmount = costAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
