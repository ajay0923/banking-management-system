package com.bank.dto;

import com.bank.enums.Role;
import com.bank.enums.UserStatus;
import java.time.LocalDate;

public record UserUpdateRequest(
        String name,
        String username,
        String password,
        String email,
        String phoneNumber,
        String address,
        String pinCode,
        LocalDate dateOfBirth,
        String gender,
        Role role,
        UserStatus status,
        Long branchId
) {
}
