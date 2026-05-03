package com.bank.dto;

import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        Long userId,
        String phoneNumber,
        String name,
        String email,
        String address,
        String pinCode,
        String gender,
        Long branchId,
        String transactionPin
) {
}
