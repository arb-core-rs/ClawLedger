package com.clawledger.controller;

import com.clawledger.common.ApiResponse;
import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.security.CurrentActorService;
import com.clawledger.service.AuthService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Validated
public class AuthController {
    private final AuthService authService;
    private final CurrentActorService currentActorService;

    public AuthController(AuthService authService, CurrentActorService currentActorService) {
        this.authService = authService;
        this.currentActorService = currentActorService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest request) {
        AuthService.LoginResult result = authService.login(request.account(), request.password());
        return ApiResponse.ok(Map.of(
                "access_token", result.accessToken(),
                "expires_in", 7200,
                "user", Map.of(
                        "id", result.user().getId(),
                        "display_name", result.user().getDisplayName(),
                        "locale", result.user().getLocale(),
                        "timezone", result.user().getTimezone()
                )
        ), RequestIdHolder.get());
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        var user = authService.getUser(currentActorService.requireUserId());
        return ApiResponse.ok(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "username", user.getUsername(),
                "display_name", user.getDisplayName(),
                "locale", user.getLocale(),
                "timezone", user.getTimezone()
        ), RequestIdHolder.get());
    }

    public record LoginRequest(@NotBlank String account, @NotBlank String password) {}
}
