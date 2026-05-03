package com.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record OtpVerifyRequest(
        @NotBlank String mobileNumber,
        @NotBlank String otpUid,
        @NotBlank String otp
) {
}
