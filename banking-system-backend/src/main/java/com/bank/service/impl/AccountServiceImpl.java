package com.bank.service.impl;

import com.bank.dto.AccountResponse;
import com.bank.enums.AccountStatus;
import com.bank.enums.Role;
import com.bank.model.Account;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.UserRepository;
import com.bank.service.AccountService;
import com.bank.service.AuditLogService;
import com.bank.service.EmailService;
import jakarta.persistence.EntityNotFoundException;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountServiceImpl implements AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final EmailService emailService;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            UserRepository userRepository,
            AuditLogService auditLogService,
            EmailService emailService
    ) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.emailService = emailService;
    }

    /**
     * Opens an account for the logged-in customer and keeps the customer tied to a branch.
     */
    @Override
    @Transactional
    public AccountResponse createOwnAccount(String username) {
        User user = getUserByUsername(username);
        if (user.getRole() != Role.USER) {
            throw new AccessDeniedException("Only customers can own bank accounts");
        }
        return createAccount(user, user);
    }

    /**
     * Opens an account for a target USER after branch and role checks on the staff performer.
     */
    @Override
    @Transactional
    public AccountResponse createAccountForUser(Long userId, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        User owner = getUser(userId);
        if (owner.getRole() != Role.USER) {
            throw new IllegalArgumentException("Accounts can only be created for USER role");
        }
        assertSameBranchOrAdmin(performedBy, owner);
        return createAccount(owner, performedBy);
    }

    /**
     * Returns the currently logged-in customer's own account view.
     */
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getOwnAccount(String username) {
        Account account = accountRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        return AccountResponse.from(account);
    }

    /**
     * Returns a single account after enforcing owner or branch-scoped access rules.
     */
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId, String requesterUsername) {
        User requester = getUserByUsername(requesterUsername);
        Account account = getAccountOrThrow(accountId);
        if (requester.getRole() == Role.USER && !account.getUser().getId().equals(requester.getId())) {
            throw new AccessDeniedException("Users can only access their own account");
        }
        if (requester.getRole() != Role.USER) {
            assertSameBranchOrAdmin(requester, account);
        }
        return AccountResponse.from(account);
    }

    /**
     * Lists accounts visible to the requester, either globally for admin or within the requester's branch.
     */
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts(String requesterUsername) {
        User requester = getUserByUsername(requesterUsername);
        List<Account> accounts = requester.getRole() == Role.ADMIN
                ? accountRepository.findAll()
                : accountRepository.findByBranchId(getRequiredBranchId(requester));
        return accounts.stream()
                .map(AccountResponse::from)
                .toList();
    }

    /**
     * Toggles the frozen state of an account and triggers audit and email side effects.
     */
    @Override
    @Transactional
    public AccountResponse setFrozen(Long accountId, boolean frozen, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        Account account = getAccountOrThrow(accountId);
        assertSameBranchOrAdmin(performedBy, account);
        account.setStatus(frozen ? AccountStatus.FROZEN : AccountStatus.ACTIVE);
        auditLogService.logAsync(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                frozen ? "FREEZE_ACCOUNT" : "UNFREEZE_ACCOUNT",
                "Account " + account.getAccountNumber() + " status changed to " + account.getStatus()
        );
        if (account.getUser() != null && account.getUser().getEmail() != null) {
            emailService.sendTextEmail(
                    account.getUser().getEmail(),
                    frozen ? "Account frozen" : "Account reactivated",
                    "Account " + account.getAccountNumber() + " is now " + account.getStatus() + "."
            );
        }
        return AccountResponse.from(account);
    }

    /**
     * Soft-deletes an account by moving it to SUSPENDED status instead of removing the row.
     */
    @Override
    @Transactional
    public void deleteAccount(Long accountId, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        Account account = getAccountOrThrow(accountId);
        assertSameBranchOrAdmin(performedBy, account);
        String accountNumber = account.getAccountNumber();
        account.setStatus(AccountStatus.SUSPENDED);
        auditLogService.logAsync(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                "DELETE_ACCOUNT",
                "Deleted account " + accountNumber
        );
        if (account.getUser() != null && account.getUser().getEmail() != null) {
            emailService.sendTextEmail(
                    account.getUser().getEmail(),
                    "Account closure processed",
                    "Account " + accountNumber + " has been moved to SUSPENDED status."
            );
        }
    }

    /**
     * Shared account-creation routine used by both self-service and staff-assisted flows.
     */
    private AccountResponse createAccount(User owner, User performedBy) {
        accountRepository.findByUserId(owner.getId()).ifPresent(existing -> {
            throw new IllegalStateException("User already has an account");
        });
        if (owner.getBranch() == null) {
            owner.setBranch(performedBy.getBranch());
        }
        Account account = accountRepository.save(new Account(owner, generateAccountNumber()));
        account.setBranch(owner.getBranch() != null ? owner.getBranch() : performedBy.getBranch());
        auditLogService.logAsync(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                "CREATE_ACCOUNT",
                "Created account " + account.getAccountNumber() + " for " + owner.getUsername()
        );
        if (owner.getEmail() != null) {
            emailService.sendTextEmail(
                    owner.getEmail(),
                    "Bank account created",
                    "Your account " + account.getAccountNumber() + " is ready for use."
            );
        }
        return AccountResponse.from(account);
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "10" + RANDOM.nextLong(1_000_000_000L, 9_999_999_999L);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private Account getAccountOrThrow(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    /**
     * Ensures non-admin callers can only act on users from their own branch.
     */
    private void assertSameBranchOrAdmin(User requester, User targetUser) {
        if (requester.getRole() == Role.ADMIN) {
            return;
        }
        Long requesterBranchId = getRequiredBranchId(requester);
        Long targetBranchId = targetUser != null && targetUser.getBranch() != null ? targetUser.getBranch().getId() : null;
        if (targetBranchId == null || !requesterBranchId.equals(targetBranchId)) {
            throw new AccessDeniedException("Branch access denied");
        }
    }

    /**
     * Ensures non-admin callers can only act on accounts from their own branch.
     */
    private void assertSameBranchOrAdmin(User requester, Account account) {
        if (requester.getRole() == Role.ADMIN) {
            return;
        }
        Long requesterBranchId = getRequiredBranchId(requester);
        Long accountBranchId = account.getBranch() != null ? account.getBranch().getId() : null;
        if (accountBranchId == null || !requesterBranchId.equals(accountBranchId)) {
            throw new AccessDeniedException("Branch access denied");
        }
    }

    private Long getRequiredBranchId(User user) {
        if (user.getBranch() == null) {
            throw new AccessDeniedException("Branch is not assigned");
        }
        return user.getBranch().getId();
    }
}
