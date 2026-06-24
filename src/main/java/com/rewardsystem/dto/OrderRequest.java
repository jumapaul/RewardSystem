package com.rewardsystem.dto;

import java.math.BigDecimal;

public record OrderRequest(
        Integer userId,
        Integer totalItems,
        BigDecimal totalAmount
) {
}
