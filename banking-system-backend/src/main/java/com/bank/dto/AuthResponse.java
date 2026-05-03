package com.bank.dto;

import com.bank.enums.Role;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        String name,
        Role role,
        Long branchId
) {
}
