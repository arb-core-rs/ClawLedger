package com.clawledger.service;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import com.clawledger.domain.User;
import com.clawledger.repository.UserRepository;
import com.clawledger.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResult login(String account, String password) {
        User user = userRepository.findByEmail(account)
                .or(() -> userRepository.findByUsername(account))
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "invalid credentials"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "invalid credentials");
        }
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        return new LoginResult(jwtService.generate(user.getId()), user);
    }

    public User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "user not found"));
    }

    public record LoginResult(String accessToken, User user) {}
}
