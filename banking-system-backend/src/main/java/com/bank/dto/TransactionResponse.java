package com.bank.dto;

import com.bank.enums.TransactionType;
import com.bank.model.Transaction;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long accountId,
        String accountNumber,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceBeforeTransaction,
        BigDecimal balanceAfterTransaction,
        Instant timestamp,
        String performedBy,
        String targetAccountNumber,
        String referenceId,
        String status,
        String transactionType,
        String description
) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getId(),
                transaction.getAccount().getAccountNumber(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceBeforeTransaction(),
                transaction.getBalanceAfterTransaction(),
                transaction.getTimestamp(),
                transaction.getPerformedBy().getUsername(),
                transaction.getTargetAccountNumber(),
                transaction.getReferenceId(),
                transaction.getStatus() != null ? transaction.getStatus().name() : null,
                transaction.getTransactionType() != null ? transaction.getTransactionType().name() : null,
                transaction.getDescription()
        );
    }
}
