package com.bank.controller;

import com.bank.dto.AccountResponse;
import com.bank.dto.MoneyRequest;
import com.bank.dto.PinRequest;
import com.bank.dto.TransactionResponse;
import com.bank.dto.TransferRequest;
import com.bank.dto.UserResponse;
import com.bank.enums.AccountStatus;
import com.bank.model.Account;
import com.bank.repository.AccountRepository;
import com.bank.repository.AccountStatementRepository;
import com.bank.model.AccountStatement;
import com.bank.repository.UserRepository;
import com.bank.service.AccountService;
import com.bank.service.OtpService;
import com.bank.service.TransactionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('USER')")
public class UserController {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final AccountStatementRepository accountStatementRepository;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserRepository userRepository,
            AccountRepository accountRepository,
            AccountStatementRepository accountStatementRepository,
            AccountService accountService,
            TransactionService transactionService,
            OtpService otpService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.accountStatementRepository = accountStatementRepository;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.otpService = otpService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    public UserResponse me(Principal principal) {
        return userRepository.findByUsername(principal.getName())
                .map(UserResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> createOwnAccount(Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createOwnAccount(principal.getName()));
    }

    @GetMapping("/accounts/me")
    public AccountResponse getOwnAccount(Principal principal) {
        return accountService.getOwnAccount(principal.getName());
    }

    @PostMapping("/withdraw")
    public TransactionResponse withdraw(@Valid @RequestBody MoneyRequest request, Principal principal) {
        return transactionService.withdraw(request, principal.getName());
    }

    @PostMapping("/transfer")
    public List<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request, Principal principal) {
        return transactionService.transfer(request, principal.getName());
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> getOwnTransactions(Principal principal) {
        return transactionService.getOwnTransactions(principal.getName());
    }

    @PostMapping("/pin")
    public AccountResponse generatePin(@Valid @RequestBody PinRequest request, Principal principal) {
        Account account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        if (!account.getUser().getUsername().equals(principal.getName())) {
            throw new IllegalArgumentException("Account not found");
        }
        if (request.otpUid() == null || request.otp() == null) {
            throw new IllegalArgumentException("OTP verification is required to generate a PIN");
        }
        boolean verified = otpService.verifyOtp(account.getUser().getPhoneNumber(), request.otpUid(), request.otp());
        if (!verified) {
            throw new IllegalArgumentException("OTP verification failed");
        }
        account.setTransactionPin(passwordEncoder.encode(request.pin()));
        account.setFailedPinAttempts(0);
        return AccountResponse.from(accountRepository.save(account));
    }

    @DeleteMapping("/accounts/me")
    public AccountResponse deleteOwnAccount(Principal principal) {
        Account account = accountRepository.findByUserUsername(principal.getName())
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        account.setStatus(AccountStatus.SUSPENDED);
        return AccountResponse.from(accountRepository.save(account));
    }

    @GetMapping("/statements/download")
    public ResponseEntity<byte[]> downloadStatement(
            Principal principal,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        Account account = accountRepository.findByUserUsername(principal.getName())
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        String fileId = "STMT" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        accountStatementRepository.save(new AccountStatement(account, fileId));
        List<TransactionResponse> transactions = transactionService.getOwnTransactions(principal.getName()).stream()
                .filter(transaction -> withinRange(transaction.timestamp(), from, to))
                .toList();
        StringBuilder builder = new StringBuilder();
        builder.append("Account Statement\n");
        builder.append("Account Number,").append(account.getAccountNumber()).append("\n");
        builder.append("Balance,").append(account.getBalance()).append("\n\n");
        builder.append("Date,Type,Amount,Balance After,Reference\n");
        transactions.forEach(transaction ->
                builder.append(transaction.timestamp()).append(',')
                        .append(transaction.transactionType()).append(',')
                        .append(transaction.amount()).append(',')
                        .append(transaction.balanceAfterTransaction()).append(',')
                        .append(transaction.referenceId()).append('\n')
        );
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileId + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    private boolean withinRange(Instant timestamp, LocalDate from, LocalDate to) {
        if (timestamp == null) {
            return false;
        }
        LocalDate transactionDate = timestamp.atZone(ZoneOffset.UTC).toLocalDate();
        if (from != null && transactionDate.isBefore(from)) {
            return false;
        }
        if (to != null && transactionDate.isAfter(to)) {
            return false;
        }
        return true;
    }
}
