package com.bank.dto;

import jakarta.validation.constraints.NotBlank;

public record BranchRequest(
        @NotBlank String branch,
        @NotBlank String branchCode,
        @NotBlank String ifscCode,
        @NotBlank String pincode,
        String address
) {
}
