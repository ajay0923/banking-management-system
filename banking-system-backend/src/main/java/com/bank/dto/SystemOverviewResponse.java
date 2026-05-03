package com.bank.dto;

import java.math.BigDecimal;

public record SystemOverviewResponse(
        long totalUsers,
        long totalAccounts,
        long activeAccounts,
        long totalTransactions,
        BigDecimal totalBalances
) {
}
