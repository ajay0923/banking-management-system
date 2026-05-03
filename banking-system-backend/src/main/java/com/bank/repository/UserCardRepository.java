package com.bank.repository;

import com.bank.enums.CardStatus;
import com.bank.model.UserCard;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCardRepository extends JpaRepository<UserCard, Long> {

    List<UserCard> findByUserUsernameOrderByCreatedAtDesc(String username);

    List<UserCard> findAllByOrderByCreatedAtDesc();

    List<UserCard> findByAccountBranchIdOrderByCreatedAtDesc(Long branchId);

    Optional<UserCard> findFirstByAccountIdAndStatusInOrderByCreatedAtDesc(Long accountId, List<CardStatus> statuses);
}
