package com.bank.dto;

import com.bank.enums.BranchStatus;
import com.bank.model.BranchLocation;

public record BranchResponse(
        Long id,
        String branch,
        String branchCode,
        String ifscCode,
        BranchStatus status,
        String pincode,
        String address
) {
    public static BranchResponse from(BranchLocation branch) {
        return new BranchResponse(
                branch.getId(),
                branch.getBranch(),
                branch.getBranchCode(),
                branch.getIfscCode(),
                branch.getStatus(),
                branch.getPincode(),
                branch.getAddress()
        );
    }
}
