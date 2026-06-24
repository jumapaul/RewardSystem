package com.rewardsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VirtualAccountResponse(
        Integer id,
        Integer userId,
        BigDecimal currentBalance,
        LocalDateTime createdAt,
        LocalDateTime updateAt
) {
}
