package com.bank.service;

import com.bank.dto.MoneyRequest;
import com.bank.dto.TransactionResponse;
import com.bank.dto.TransferRequest;
import java.util.List;

public interface TransactionService {

    TransactionResponse deposit(MoneyRequest request, String performedByUsername);

    TransactionResponse withdraw(MoneyRequest request, String username);

    List<TransactionResponse> transfer(TransferRequest request, String username);

    List<TransactionResponse> getOwnTransactions(String username);

    List<TransactionResponse> getTransactionsForAccount(Long accountId, String requesterUsername);

    List<TransactionResponse> getAllTransactions(String requesterUsername);
}
