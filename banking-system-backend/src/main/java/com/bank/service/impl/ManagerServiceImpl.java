package com.bank.service.impl;

import com.bank.dto.AccountResponse;
import com.bank.dto.AuditLogResponse;
import com.bank.dto.SystemOverviewResponse;
import com.bank.dto.TransactionResponse;
import com.bank.dto.UserResponse;
import com.bank.enums.AccountStatus;
import com.bank.enums.Role;
import com.bank.model.Account;
import com.bank.model.AuditLog;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.AuditLogRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.service.ManagerService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagerServiceImpl implements ManagerService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogRepository auditLogRepository;

    public ManagerServiceImpl(
            UserRepository userRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AuditLogRepository auditLogRepository
    ) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Aggregates branch or bank-wide totals used by manager/admin overview dashboards.
     */
    @Override
    @Transactional(readOnly = true)
    public SystemOverviewResponse getOverview(String requesterUsername) {
        User requester = getUser(requesterUsername);
        List<Account> accounts = scopedAccounts(requester);
        long activeAccounts = accounts.stream()
                .filter(account -> account.getStatus() == AccountStatus.ACTIVE)
                .count();
        BigDecimal totalBalances = accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SystemOverviewResponse(
                scopedUsers(requester).size(),
                accounts.size(),
                activeAccounts,
                scopedTransactions(requester).size(),
                totalBalances
        );
    }

    /**
     * Returns audit history visible to the requester, filtered to a branch for non-admin callers.
     */
    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResponse> getAuditLogs(String requesterUsername) {
        User requester = getUser(requesterUsername);
        List<AuditLog> auditLogs = requester.getRole() == Role.ADMIN
                ? auditLogRepository.findAllByOrderByTimestampDesc()
                : auditLogRepository.findAllByOrderByTimestampDesc().stream()
                        .filter(log -> userRepository.findByUsername(log.getActorUsername())
                                .map(actor -> actor.getBranch() != null
                                        && requester.getBranch() != null
                                        && actor.getBranch().getId().equals(requester.getBranch().getId()))
                                .orElse(false))
                        .toList();
        return auditLogs.stream()
                .map(AuditLogResponse::from)
                .toList();
    }

    /**
     * Returns every user visible to the requester for overview and reporting pages.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(String requesterUsername) {
        return scopedUsers(getUser(requesterUsername)).stream()
                .map(UserResponse::from)
                .toList();
    }

    /**
     * Returns every account visible to the requester for overview and reporting pages.
     */
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts(String requesterUsername) {
        return scopedAccounts(getUser(requesterUsername)).stream()
                .map(AccountResponse::from)
                .toList();
    }

    /**
     * Returns every transaction visible to the requester for overview and reporting pages.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions(String requesterUsername) {
        return scopedTransactions(getUser(requesterUsername)).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private List<User> scopedUsers(User requester) {
        if (requester.getRole() == Role.ADMIN) {
            return userRepository.findAll();
        }
        Long branchId = requester.getBranch() != null ? requester.getBranch().getId() : null;
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() != Role.ADMIN)
                .filter(user -> user.getBranch() != null && user.getBranch().getId().equals(branchId))
                .toList();
    }

    private List<Account> scopedAccounts(User requester) {
        if (requester.getRole() == Role.ADMIN) {
            return accountRepository.findAll();
        }
        Long branchId = requester.getBranch() != null ? requester.getBranch().getId() : null;
        return accountRepository.findByBranchId(branchId);
    }

    private List<Transaction> scopedTransactions(User requester) {
        if (requester.getRole() == Role.ADMIN) {
            return transactionRepository.findAllByOrderByTimestampDesc();
        }
        Long branchId = requester.getBranch() != null ? requester.getBranch().getId() : null;
        return transactionRepository.findAllByOrderByTimestampDesc().stream()
                .filter(transaction -> transaction.getAccount().getBranch() != null)
                .filter(transaction -> transaction.getAccount().getBranch().getId().equals(branchId))
                .toList();
    }
}
