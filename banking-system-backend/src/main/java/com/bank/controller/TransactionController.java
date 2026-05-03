package com.bank.controller;

import com.bank.dto.MoneyRequest;
import com.bank.dto.TransactionResponse;
import com.bank.dto.TransferRequest;
import com.bank.service.TransactionService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public TransactionResponse deposit(@Valid @RequestBody MoneyRequest request, Principal principal) {
        return transactionService.deposit(request, principal.getName());
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasRole('USER')")
    public TransactionResponse withdraw(@Valid @RequestBody MoneyRequest request, Principal principal) {
        return transactionService.withdraw(request, principal.getName());
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    public List<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request, Principal principal) {
        return transactionService.transfer(request, principal.getName());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public List<TransactionResponse> myTransactions(Principal principal) {
        return transactionService.getOwnTransactions(principal.getName());
    }

    @GetMapping("/account/{accountId}")
    public List<TransactionResponse> byAccount(@PathVariable Long accountId, Principal principal) {
        return transactionService.getTransactionsForAccount(accountId, principal.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public List<TransactionResponse> allTransactions(Principal principal) {
        return transactionService.getAllTransactions(principal.getName());
    }
}
