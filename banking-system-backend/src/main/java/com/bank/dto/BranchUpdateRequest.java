package com.bank.dto;

import com.bank.enums.BranchStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BranchUpdateRequest(
        @NotBlank String branch,
        @NotBlank String branchCode,
        @NotBlank String ifscCode,
        @NotBlank String pincode,
        String address,
        @NotNull BranchStatus status
) {
}
