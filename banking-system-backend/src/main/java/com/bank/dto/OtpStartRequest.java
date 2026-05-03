package com.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record OtpStartRequest(
        @NotBlank String mobileNumber,
        String email,
        String purpose
) {
}
