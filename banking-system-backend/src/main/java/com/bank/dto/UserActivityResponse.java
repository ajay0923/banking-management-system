package com.bank.dto;

import java.util.List;

public record UserActivityResponse(
        UserResponse user,
        AccountResponse account,
        List<TransactionResponse> recentTransactions
) {
}
