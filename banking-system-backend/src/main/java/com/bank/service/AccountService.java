package com.bank.service;

import com.bank.dto.AccountResponse;
import java.util.List;

public interface AccountService {

    AccountResponse createOwnAccount(String username);

    AccountResponse createAccountForUser(Long userId, String performedByUsername);

    AccountResponse getOwnAccount(String username);

    AccountResponse getAccount(Long accountId, String requesterUsername);

    List<AccountResponse> getAllAccounts(String requesterUsername);

    AccountResponse setFrozen(Long accountId, boolean frozen, String performedByUsername);

    void deleteAccount(Long accountId, String performedByUsername);
}
