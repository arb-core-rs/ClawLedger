package com.clawledger.repository;

import com.clawledger.domain.AiRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AiRequestRepository extends JpaRepository<AiRequest, UUID> {
}
