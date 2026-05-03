package com.bank.dto;

import java.util.List;

public record BankInfoResponse(
        String name,
        String email,
        String phoneNumber,
        List<BranchResponse> branches
) {
}
