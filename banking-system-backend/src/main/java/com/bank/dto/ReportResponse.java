package com.bank.dto;

public record ReportResponse(
        long totalTransactions,
        long activeAccounts,
        long openTickets,
        long users,
        long staff
) {
}
