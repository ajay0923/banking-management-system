package com.bank.repository;

import com.bank.model.AccountStatement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountStatementRepository extends JpaRepository<AccountStatement, Long> {
}
