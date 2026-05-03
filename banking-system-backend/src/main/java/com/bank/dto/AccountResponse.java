package com.bank.dto;

import com.bank.enums.AccountStatus;
import com.bank.model.Account;
import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        Long userId,
        String ownerUsername,
        String ownerName,
        String phoneNumber,
        String accountNumber,
        BigDecimal balance,
        AccountStatus status,
        Long branchId,
        String branchName,
        String ifscCode,
        Long version
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUser() != null ? account.getUser().getId() : null,
                account.getUser() != null ? account.getUser().getUsername() : null,
                account.getUser() != null ? account.getUser().getName() : null,
                account.getUser() != null ? account.getUser().getPhoneNumber() : null,
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus(),
                account.getBranch() != null ? account.getBranch().getId() : null,
                account.getBranch() != null ? account.getBranch().getBranch() : null,
                account.getBranch() != null ? account.getBranch().getIfscCode() : null,
                account.getVersion()
        );
    }
}
