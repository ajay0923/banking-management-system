package com.bank.service;

import com.bank.dto.AccountResponse;
import com.bank.dto.AuditLogResponse;
import com.bank.dto.SystemOverviewResponse;
import com.bank.dto.TransactionResponse;
import com.bank.dto.UserResponse;
import java.util.List;

public interface ManagerService {

    SystemOverviewResponse getOverview(String requesterUsername);

    List<AuditLogResponse> getAuditLogs(String requesterUsername);

    List<UserResponse> getAllUsers(String requesterUsername);

    List<AccountResponse> getAllAccounts(String requesterUsername);

    List<TransactionResponse> getAllTransactions(String requesterUsername);
}
