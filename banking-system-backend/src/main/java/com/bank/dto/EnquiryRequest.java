package com.bank.dto;

import com.bank.enums.EnquiryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnquiryRequest(
        @NotNull EnquiryType type,
        @NotBlank String description
) {
}
