package com.bank.repository;

import com.bank.model.Account;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByUserId(Long userId);

    Optional<Account> findByUserUsername(String username);

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findByUserPhoneNumber(String phoneNumber);

    List<Account> findByBranchId(Long branchId);

    boolean existsByAccountNumber(String accountNumber);
}
