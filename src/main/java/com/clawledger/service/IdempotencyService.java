package com.clawledger.service;

import com.clawledger.config.IdempotencyProperties;
import com.clawledger.domain.IdempotencyRecord;
import com.clawledger.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class IdempotencyService {
    private final IdempotencyRecordRepository repository;
    private final IdempotencyProperties properties;

    public IdempotencyService(IdempotencyRecordRepository repository, IdempotencyProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public Optional<String> findResponse(String scope, String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return repository.findByScopeAndKeyHash(scope, hash(key))
                .filter(record -> record.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(IdempotencyRecord::getResponseBody);
    }

    public void saveResponse(String scope, String key, String responseBody) {
        if (key == null || key.isBlank()) {
            return;
        }
        repository.findByScopeAndKeyHash(scope, hash(key)).ifPresentOrElse(record -> {
            record.setResponseBody(responseBody);
            record.setExpiresAt(LocalDateTime.now().plusSeconds(properties.ttlSeconds()));
            repository.save(record);
        }, () -> {
            IdempotencyRecord record = new IdempotencyRecord();
            record.setScope(scope);
            record.setKeyHash(hash(key));
            record.setResponseBody(responseBody);
            record.setExpiresAt(LocalDateTime.now().plusSeconds(properties.ttlSeconds()));
            repository.save(record);
        });
    }

    private String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
