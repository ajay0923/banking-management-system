package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TransactionRequest(
        @NotNull Long accountId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotBlank String targetAccountNumber
) {
}
