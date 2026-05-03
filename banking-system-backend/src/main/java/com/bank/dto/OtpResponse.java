package com.bank.dto;

import java.time.Instant;

public record OtpResponse(
        String otpUid,
        Instant expiresAt,
        String message
) {
}
