package com.bank.dto;

import com.bank.enums.Role;
import com.bank.enums.UserStatus;
import com.bank.model.User;
import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String username,
        String email,
        String phoneNumber,
        Role role,
        UserStatus status,
        Long branchId,
        String branchName,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getStatus(),
                user.getBranch() != null ? user.getBranch().getId() : null,
                user.getBranch() != null ? user.getBranch().getBranch() : null,
                user.getCreatedAt()
        );
    }
}
