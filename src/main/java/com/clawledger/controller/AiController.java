package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.AiService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Validated
public class AiController {
    private final AiService aiService;
    private final CurrentActorService currentActorService;

    public AiController(AiService aiService, CurrentActorService currentActorService) {
        this.aiService = aiService;
        this.currentActorService = currentActorService;
    }

    @PostMapping("/ai/parse-booking")
    public ApiResponse<Map<String, Object>> parseBooking(@RequestBody ParseBookingRequest request) {
        return ApiResponse.ok(
                aiService.parseBooking(currentActorService.requireUserId(), request.ledgerId(), request.text()),
                RequestIdHolder.get()
        );
    }

    @PostMapping("/ledgers/{ledgerId}/ai/explain-monthly-report")
    public ApiResponse<Map<String, Object>> explainMonthly(
            @PathVariable UUID ledgerId,
            @RequestBody ExplainMonthlyRequest request
    ) {
        return ApiResponse.ok(
                aiService.explainMonthly(currentActorService.requireUserId(), ledgerId, request.year(), request.month()),
                RequestIdHolder.get()
        );
    }

    public record ParseBookingRequest(@NotNull UUID ledgerId, @NotBlank String text) {}
    public record ExplainMonthlyRequest(int year, int month) {}
}
