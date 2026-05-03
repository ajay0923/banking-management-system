package com.bank.service.impl;

import com.bank.dto.MoneyRequest;
import com.bank.dto.TransactionResponse;
import com.bank.dto.TransferRequest;
import com.bank.enums.AccountStatus;
import com.bank.enums.LedgerType;
import com.bank.enums.Role;
import com.bank.enums.TransactionStatus;
import com.bank.enums.TransactionType;
import com.bank.exception.InsufficientBalanceException;
import com.bank.model.Account;
import com.bank.model.AuditLog;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.AuditLogRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.service.EmailService;
import com.bank.service.TransactionService;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public TransactionServiceImpl(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /**
     * Credits money into a branch-visible account and records both audit and transaction history.
     */
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 50, multiplier = 2)
    )
    @Transactional
    public TransactionResponse deposit(MoneyRequest request, String performedByUsername) {
        User performedBy = getUser(performedByUsername);
        Account account = getAccount(request.accountId());
        assertPositive(request.amount());
        assertActive(account);
        assertSameBranchOrAdmin(performedBy, account);

        BigDecimal before = account.getBalance();
        account.setBalance(before.add(request.amount()));
        Transaction transaction = transactionRepository.save(new Transaction(
                account,
                TransactionType.DEPOSIT,
                request.amount(),
                performedBy,
                null,
                "Deposit by " + performedBy.getUsername()
        ));
        decorateLedger(transaction, null, account, LedgerType.CREDIT, before, account.getBalance());
        auditLogRepository.save(new AuditLog(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                "DEPOSIT",
                "Deposited " + request.amount() + " into " + account.getAccountNumber()
        ));
        accountRepository.flush();
        transactionRepository.flush();
        sendAccountEmail(
                account,
                "Deposit received",
                """
                Dear Customer,

                A deposit of %s was completed on account %s.
                Balance before: %s
                Balance after: %s
                """.formatted(request.amount(), account.getAccountNumber(), before, account.getBalance())
        );
        return TransactionResponse.from(transaction);
    }

    /**
     * Debits money from the caller's own active account after ownership and balance checks.
     */
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 50, multiplier = 2)
    )
    @Transactional
    public TransactionResponse withdraw(MoneyRequest request, String username) {
        User user = getUser(username);
        Account account = getAccount(request.accountId());
        assertPositive(request.amount());
        assertOwner(user, account);
        assertActive(account);
        assertSufficientBalance(account, request.amount());

        BigDecimal before = account.getBalance();
        account.setBalance(before.subtract(request.amount()));
        Transaction transaction = transactionRepository.save(new Transaction(
                account,
                TransactionType.WITHDRAW,
                request.amount().negate(),
                user,
                null,
                "Customer withdrawal"
        ));
        decorateLedger(transaction, account, null, LedgerType.DEBIT, before, account.getBalance());
        auditLogRepository.save(new AuditLog(
                user.getUsername(),
                user.getRole().name(),
                "WITHDRAW",
                "Withdrew " + request.amount() + " from " + account.getAccountNumber()
        ));
        accountRepository.flush();
        transactionRepository.flush();
        sendAccountEmail(
                account,
                "Withdrawal completed",
                """
                Dear Customer,

                A withdrawal of %s was completed on account %s.
                Balance before: %s
                Balance after: %s
                """.formatted(request.amount(), account.getAccountNumber(), before, account.getBalance())
        );
        return TransactionResponse.from(transaction);
    }

    /**
     * Moves money between two active accounts in one transaction and writes matching debit/credit rows.
     */
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 50, multiplier = 2)
    )
    @Transactional
    public List<TransactionResponse> transfer(TransferRequest request, String username) {
        User user = getUser(username);
        Account source = getAccount(request.fromAccountId());
        Account target = accountRepository.findByAccountNumber(request.targetAccountNumber())
                .orElseThrow(() -> new EntityNotFoundException("Target account not found"));
        assertPositive(request.amount());
        assertOwner(user, source);
        assertActive(source);
        assertActive(target);
        assertPin(source, request.pin());

        if (source.getId().equals(target.getId())) {
            throw new IllegalArgumentException("Cannot transfer money to the same account");
        }
        assertSufficientBalance(source, request.amount());

        BigDecimal sourceBefore = source.getBalance();
        BigDecimal targetBefore = target.getBalance();
        source.setBalance(sourceBefore.subtract(request.amount()));
        target.setBalance(targetBefore.add(request.amount()));
        String referenceId = generateReferenceId();

        Transaction outgoing = transactionRepository.save(new Transaction(
                source,
                TransactionType.TRANSFER,
                request.amount().negate(),
                user,
                target.getAccountNumber(),
                "Transfer to " + target.getAccountNumber()
        ));
        decorateLedger(outgoing, source, target, LedgerType.DEBIT, sourceBefore, source.getBalance(), referenceId);
        Transaction incoming = transactionRepository.save(new Transaction(
                target,
                TransactionType.TRANSFER,
                request.amount(),
                user,
                source.getAccountNumber(),
                "Transfer from " + source.getAccountNumber()
        ));
        decorateLedger(incoming, source, target, LedgerType.CREDIT, targetBefore, target.getBalance(), referenceId + "R");
        auditLogRepository.save(new AuditLog(
                user.getUsername(),
                user.getRole().name(),
                "TRANSFER",
                "Transferred " + request.amount() + " from " + source.getAccountNumber() + " to " + target.getAccountNumber()
        ));
        accountRepository.flush();
        transactionRepository.flush();
        sendAccountEmail(
                source,
                "Transfer sent",
                """
                Dear Customer,

                %s was transferred from account %s to account %s.
                Balance before: %s
                Balance after: %s
                Reference: %s
                """.formatted(request.amount(), source.getAccountNumber(), target.getAccountNumber(), sourceBefore, source.getBalance(), referenceId)
        );
        sendAccountEmail(
                target,
                "Transfer received",
                """
                Dear Customer,

                %s was received into account %s from account %s.
                Balance before: %s
                Balance after: %s
                Reference: %sR
                """.formatted(request.amount(), target.getAccountNumber(), source.getAccountNumber(), targetBefore, target.getBalance(), referenceId)
        );
        return List.of(TransactionResponse.from(outgoing), TransactionResponse.from(incoming));
    }

    /**
     * Returns the current customer's transaction history in reverse chronological order.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getOwnTransactions(String username) {
        return transactionRepository.findByAccountUserUsernameOrderByTimestampDesc(username).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    /**
     * Returns transactions for one account after applying owner or branch visibility checks.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsForAccount(Long accountId, String requesterUsername) {
        User requester = getUser(requesterUsername);
        Account account = getAccount(accountId);
        if (requester.getRole() == Role.USER) {
            assertOwner(requester, account);
        } else {
            assertSameBranchOrAdmin(requester, account);
        }
        return transactionRepository.findByAccountIdOrderByTimestampDesc(accountId).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    /**
     * Returns all transactions visible to the requester, globally for admins or branch-scoped otherwise.
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions(String requesterUsername) {
        User requester = getUser(requesterUsername);
        List<Transaction> transactions = requester.getRole() == Role.ADMIN
                ? transactionRepository.findAllByOrderByTimestampDesc()
                : transactionRepository.findAllByOrderByTimestampDesc().stream()
                        .filter(transaction -> transaction.getAccount().getBranch() != null)
                        .filter(transaction -> requester.getBranch() != null)
                        .filter(transaction -> requester.getBranch().getId().equals(transaction.getAccount().getBranch().getId()))
                        .toList();
        return transactions.stream()
                .map(TransactionResponse::from)
                .toList();
    }

    private void assertPositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private void assertActive(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is frozen");
        }
    }

    private void assertOwner(User user, Account account) {
        if (!account.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Users can only transact from their own account");
        }
    }

    private void assertSameBranchOrAdmin(User user, Account account) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        Long userBranchId = user.getBranch() != null ? user.getBranch().getId() : null;
        Long accountBranchId = account.getBranch() != null ? account.getBranch().getId() : null;
        if (userBranchId == null || accountBranchId == null || !userBranchId.equals(accountBranchId)) {
            throw new AccessDeniedException("Branch access denied");
        }
    }

    /**
     * Verifies the transaction PIN and freezes the account after repeated failed attempts.
     */
    private void assertPin(Account account, String pin) {
        if (account.getTransactionPin() == null || account.getTransactionPin().isBlank()) {
            throw new IllegalStateException("Generate transaction PIN before transfer");
        }
        if (pin == null || !passwordEncoder.matches(pin, account.getTransactionPin())) {
            int attempts = account.getFailedPinAttempts() + 1;
            account.setFailedPinAttempts(attempts);
            account.setLastFailedAttempt(Instant.now());
            if (attempts >= 3) {
                account.setStatus(AccountStatus.FROZEN);
                account.setFreezeReason("Transaction PIN failed 3 times");
            }
            throw new AccessDeniedException("Invalid transaction PIN");
        }
        account.setFailedPinAttempts(0);
        account.setLastFailedAttempt(null);
    }

    private void assertSufficientBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    /**
     * Fills ledger metadata such as direction, before/after balances, and reference ids.
     */
    private void decorateLedger(
            Transaction transaction,
            Account from,
            Account to,
            LedgerType ledgerType,
            BigDecimal before,
            BigDecimal after
    ) {
        decorateLedger(transaction, from, to, ledgerType, before, after, generateReferenceId());
    }

    private void decorateLedger(
            Transaction transaction,
            Account from,
            Account to,
            LedgerType ledgerType,
            BigDecimal before,
            BigDecimal after,
            String referenceId
    ) {
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setTransactionType(ledgerType);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setBalanceBeforeTransaction(before);
        transaction.setBalanceAfterTransaction(after);
        transaction.setReferenceId(referenceId);
    }

    private String generateReferenceId() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    /**
     * Sends customer-facing transaction emails without failing the main financial operation if email fails.
     */
    private void sendAccountEmail(Account account, String subject, String body) {
        if (account.getUser() != null && account.getUser().getEmail() != null) {
            emailService.sendTextEmail(account.getUser().getEmail(), subject, body);
        }
    }
}
