package com.bank.controller;

import com.bank.dto.BranchRequest;
import com.bank.dto.BranchResponse;
import com.bank.dto.BranchUpdateRequest;
import com.bank.dto.CreateUserRequest;
import com.bank.dto.UserActivityResponse;
import com.bank.dto.UserResponse;
import com.bank.dto.UserUpdateRequest;
import com.bank.enums.BranchStatus;
import com.bank.enums.Role;
import com.bank.model.BranchLocation;
import com.bank.repository.BranchLocationRepository;
import com.bank.service.StaffService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final BranchLocationRepository branchLocationRepository;
    private final StaffService staffService;

    public AdminController(
            BranchLocationRepository branchLocationRepository,
            StaffService staffService
    ) {
        this.branchLocationRepository = branchLocationRepository;
        this.staffService = staffService;
    }

    @GetMapping("/branches")
    public List<BranchResponse> branches() {
        return branchLocationRepository.findAll().stream().map(BranchResponse::from).toList();
    }

    @PostMapping("/branches")
    public BranchResponse createBranch(@Valid @RequestBody BranchRequest request) {
        BranchLocation branch = branchLocationRepository.save(new BranchLocation(
                request.branch(),
                request.branchCode(),
                request.ifscCode(),
                request.pincode(),
                request.address()
        ));
        return BranchResponse.from(branch);
    }

    @PatchMapping("/branches/{branchId}/status")
    public BranchResponse updateBranchStatus(@PathVariable Long branchId, @RequestParam BranchStatus status) {
        BranchLocation branch = branchLocationRepository.findById(branchId)
                .orElseThrow(() -> new EntityNotFoundException("Branch not found"));
        branch.setStatus(status);
        return BranchResponse.from(branchLocationRepository.save(branch));
    }

    @PutMapping("/branches/{branchId}")
    public BranchResponse updateBranch(@PathVariable Long branchId, @Valid @RequestBody BranchUpdateRequest request) {
        BranchLocation branch = branchLocationRepository.findById(branchId)
                .orElseThrow(() -> new EntityNotFoundException("Branch not found"));
        branch.setBranch(request.branch());
        branch.setBranchCode(request.branchCode());
        branch.setIfscCode(request.ifscCode());
        branch.setPincode(request.pincode());
        branch.setAddress(request.address());
        branch.setStatus(request.status());
        return BranchResponse.from(branchLocationRepository.save(branch));
    }

    @PostMapping("/users")
    public UserResponse createStaffOrManager(@Valid @RequestBody CreateUserRequest request, Principal principal) {
        if (request.role() != Role.MANAGER && request.role() != Role.STAFF) {
            throw new IllegalArgumentException("Admin can create only MANAGER and STAFF records");
        }
        return staffService.createUser(request, principal.getName());
    }

    @GetMapping("/users")
    public List<UserResponse> users(@RequestParam(required = false) Role role, Principal principal) {
        return staffService.getUsers(principal.getName(), role);
    }

    @PutMapping("/users/{userId}")
    public UserResponse updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request,
            Principal principal
    ) {
        return staffService.updateUser(userId, request, principal.getName());
    }

    @DeleteMapping("/users/{userId}")
    public void deleteUser(@PathVariable Long userId, Principal principal) {
        staffService.deleteUser(userId, principal.getName());
    }

    @GetMapping("/users/{userId}/activity")
    public UserActivityResponse userActivity(@PathVariable Long userId, Principal principal) {
        return staffService.getUserActivity(userId, principal.getName());
    }
}
