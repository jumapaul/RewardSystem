package com.rewardsystem.dto;

import java.time.LocalDateTime;

public record ApiKeyResponse(
        String key,
        Boolean isActive,
        String label,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        LocalDateTime lastUsedAt,
        Integer userId
) {
}
