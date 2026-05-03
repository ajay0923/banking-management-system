package com.bank.repository;

import com.bank.model.AccountHolderDetails;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountHolderDetailsRepository extends JpaRepository<AccountHolderDetails, Long> {

    Optional<AccountHolderDetails> findByAccountId(Long accountId);
}
