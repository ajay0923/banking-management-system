package com.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 80) String username,
        @NotBlank @Size(min = 6, max = 120) String password,
        String name,
        String email,
        String phoneNumber,
        String address,
        String pinCode,
        LocalDate dateOfBirth,
        String gender,
        Long branchId
) {
}
