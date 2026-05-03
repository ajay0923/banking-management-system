package com.bank.dto;

import com.bank.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateUserRequest(
        @NotBlank @Size(min = 3, max = 80) String username,
        @NotBlank @Size(min = 6, max = 120) String password,
        @NotNull Role role,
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
