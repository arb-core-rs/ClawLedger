package com.clawledger.security;

import com.clawledger.common.ErrorCode;
import com.clawledger.common.exception.ApiException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CurrentActorService {
    public UUID requireUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null || "internal".equals(authentication.getPrincipal())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "user authentication required");
        }
        return UUID.fromString(authentication.getName());
    }

    public boolean isInternal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && "internal".equals(authentication.getName());
    }
}
