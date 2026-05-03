package com.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PinRequest(
        @NotNull Long accountId,
        @NotBlank String pin,
        String otpUid,
        String otp
) {
}
