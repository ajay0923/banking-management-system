package com.bank.controller;

import com.bank.dto.CreateUserRequest;
import com.bank.dto.AccountResponse;
import com.bank.dto.AuditLogResponse;
import com.bank.dto.SystemOverviewResponse;
import com.bank.dto.TransactionResponse;
import com.bank.dto.UserActivityResponse;
import com.bank.dto.UserResponse;
import com.bank.dto.UserUpdateRequest;
import com.bank.enums.Role;
import com.bank.service.ManagerService;
import com.bank.service.StaffService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerController {

    private final ManagerService managerService;
    private final StaffService staffService;

    public ManagerController(ManagerService managerService, StaffService staffService) {
        this.managerService = managerService;
        this.staffService = staffService;
    }

    @GetMapping("/overview")
    public SystemOverviewResponse overview(Principal principal) {
        return managerService.getOverview(principal.getName());
    }

    @GetMapping("/audit-logs")
    public List<AuditLogResponse> auditLogs(Principal principal) {
        return managerService.getAuditLogs(principal.getName());
    }

    @GetMapping("/users")
    public List<UserResponse> users(Principal principal, @RequestParam(required = false) Role role) {
        return role == Role.STAFF
                ? staffService.getUsers(principal.getName(), Role.STAFF)
                : managerService.getAllUsers(principal.getName());
    }

    @GetMapping("/accounts")
    public List<AccountResponse> accounts(Principal principal) {
        return managerService.getAllAccounts(principal.getName());
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> transactions(Principal principal) {
        return managerService.getAllTransactions(principal.getName());
    }

    @GetMapping("/staff")
    public List<UserResponse> staff(Principal principal) {
        return staffService.getUsers(principal.getName(), Role.STAFF);
    }

    @PostMapping("/staff")
    public UserResponse createStaff(@Valid @RequestBody CreateUserRequest request, Principal principal) {
        return staffService.createUser(request, principal.getName());
    }

    @PutMapping("/staff/{userId}")
    public UserResponse updateStaff(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request,
            Principal principal
    ) {
        return staffService.updateUser(userId, request, principal.getName());
    }

    @DeleteMapping("/staff/{userId}")
    public void deleteStaff(@PathVariable Long userId, Principal principal) {
        staffService.deleteUser(userId, principal.getName());
    }

    @GetMapping("/staff/{userId}/activity")
    public UserActivityResponse staffActivity(@PathVariable Long userId, Principal principal) {
        return staffService.getUserActivity(userId, principal.getName());
    }
}
