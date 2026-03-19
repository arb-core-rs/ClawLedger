package com.clawledger.repository;

import com.clawledger.domain.AiToolCall;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AiToolCallRepository extends JpaRepository<AiToolCall, UUID> {
}
