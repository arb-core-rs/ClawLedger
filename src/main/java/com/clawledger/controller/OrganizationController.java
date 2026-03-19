package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.OrganizationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/organizations")
@Validated
public class OrganizationController {
    private final OrganizationService organizationService;
    private final CurrentActorService currentActorService;

    public OrganizationController(OrganizationService organizationService, CurrentActorService currentActorService) {
        this.organizationService = organizationService;
        this.currentActorService = currentActorService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        var organizations = organizationService.listForUser(currentActorService.requireUserId()).stream()
                .map(org -> Map.<String, Object>of(
                        "id", org.getId(),
                        "type", org.getType(),
                        "name", org.getName(),
                        "status", org.getStatus()
                )).toList();
        return ApiResponse.ok(organizations, RequestIdHolder.get());
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody CreateOrganizationRequest request) {
        var organization = organizationService.create(
                currentActorService.requireUserId(),
                request.type(),
                request.name(),
                request.timezone(),
                request.defaultLocale(),
                request.defaultCurrency()
        );
        return ApiResponse.ok(Map.of(
                "id", organization.getId(),
                "name", organization.getName(),
                "type", organization.getType(),
                "status", organization.getStatus()
        ), RequestIdHolder.get());
    }

    public record CreateOrganizationRequest(
            @NotBlank String type,
            @NotBlank String name,
            @NotBlank String timezone,
            @NotBlank String defaultLocale,
            @NotBlank String defaultCurrency
    ) {}
}
