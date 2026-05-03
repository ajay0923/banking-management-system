package com.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record ResolveTicketRequest(
        @NotBlank String comments
) {
}
