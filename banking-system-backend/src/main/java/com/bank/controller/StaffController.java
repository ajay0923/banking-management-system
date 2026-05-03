package com.bank.controller;

import com.bank.dto.AccountResponse;
import com.bank.dto.CreateAccountRequest;
import com.bank.dto.CreateUserRequest;
import com.bank.dto.FreezeAccountRequest;
import com.bank.dto.MoneyRequest;
import com.bank.dto.TransactionResponse;
import com.bank.dto.UserResponse;
import com.bank.enums.AccountStatus;
import com.bank.enums.Role;
import com.bank.model.Account;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.UserRepository;
import com.bank.service.AccountService;
import com.bank.service.StaffService;
import com.bank.service.TransactionService;
import com.bank.util.ResponseUtil;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
public class StaffController {

    private final StaffService staffService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffController(
            StaffService staffService,
            AccountService accountService,
            TransactionService transactionService,
            AccountRepository accountRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.staffService = staffService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/users")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffService.createUser(request, principal.getName()));
    }

    @DeleteMapping("/users/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public Map<String, Object> deleteUser(@PathVariable Long userId, Principal principal) {
        staffService.deleteUser(userId, principal.getName());
        return ResponseUtil.message("User deleted");
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers(Principal principal, @RequestParam(required = false) Role role) {
        return staffService.getUsers(principal.getName(), role);
    }

    @PostMapping("/accounts")
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            Principal principal
    ) {
        if (request.userId() == null && request.phoneNumber() != null) {
            User performer = userRepository.findByUsername(principal.getName()).orElseThrow();
            User linkedUser = userRepository.findByPhoneNumber(request.phoneNumber()).orElse(null);
            Account account = new Account(linkedUser, "10" + System.currentTimeMillis());
            account.setBranch(performer.getBranch());
            if (request.transactionPin() != null && !request.transactionPin().isBlank()) {
                account.setTransactionPin(passwordEncoder.encode(request.transactionPin()));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.from(accountRepository.save(account)));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccountForUser(request.userId(), principal.getName()));
    }

    @DeleteMapping("/accounts/{accountId}")
    public Map<String, Object> deleteAccount(@PathVariable Long accountId, Principal principal) {
        accountService.deleteAccount(accountId, principal.getName());
        return ResponseUtil.message("Account deleted");
    }

    @PatchMapping("/accounts/{accountId}/freeze")
    public AccountResponse freezeAccount(
            @PathVariable Long accountId,
            @RequestBody FreezeAccountRequest request,
            Principal principal
    ) {
        return accountService.setFrozen(accountId, request.frozen(), principal.getName());
    }

    @GetMapping("/accounts")
    public List<AccountResponse> getAllAccounts(Principal principal) {
        return accountService.getAllAccounts(principal.getName());
    }

    @GetMapping("/accounts/search")
    public AccountResponse searchAccount(@RequestParam String query, Principal principal) {
        User requester = userRepository.findByUsername(principal.getName()).orElseThrow();
        Account account = accountRepository.findByAccountNumber(query)
                .or(() -> accountRepository.findByUserPhoneNumber(query))
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Account not found"));
        if (requester.getRole() != Role.ADMIN) {
            Long requesterBranchId = requester.getBranch() != null ? requester.getBranch().getId() : null;
            Long accountBranchId = account.getBranch() != null ? account.getBranch().getId() : null;
            if (requesterBranchId == null || accountBranchId == null || !requesterBranchId.equals(accountBranchId)) {
                throw new org.springframework.security.access.AccessDeniedException("Branch access denied");
            }
        }
        return AccountResponse.from(account);
    }

    @PatchMapping("/accounts/{accountId}/status")
    public AccountResponse updateStatus(@PathVariable Long accountId, @RequestBody FreezeAccountRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Account not found"));
        account.setStatus(request.frozen() ? AccountStatus.FROZEN : AccountStatus.ACTIVE);
        if (!request.frozen()) {
            account.setFailedPinAttempts(0);
            account.setFreezeReason(null);
        }
        return AccountResponse.from(accountRepository.save(account));
    }

    @PostMapping("/deposit")
    public TransactionResponse deposit(@Valid @RequestBody MoneyRequest request, Principal principal) {
        return transactionService.deposit(request, principal.getName());
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> getAllTransactions(Principal principal) {
        return transactionService.getAllTransactions(principal.getName());
    }
}
