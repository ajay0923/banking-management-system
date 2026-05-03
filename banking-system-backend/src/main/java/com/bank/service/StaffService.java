package com.bank.service;

import com.bank.dto.CreateUserRequest;
import com.bank.dto.UserActivityResponse;
import com.bank.dto.UserResponse;
import com.bank.dto.UserUpdateRequest;
import com.bank.enums.Role;
import java.util.List;

public interface StaffService {

    UserResponse createUser(CreateUserRequest request, String performedByUsername);

    UserResponse updateUser(Long userId, UserUpdateRequest request, String performedByUsername);

    void deleteUser(Long userId, String performedByUsername);

    List<UserResponse> getUsers(String performedByUsername, Role role);

    UserActivityResponse getUserActivity(Long userId, String performedByUsername);
}
