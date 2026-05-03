package com.bank.repository;

import com.bank.enums.EnquiryStatus;
import com.bank.model.UserEnquiry;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserEnquiryRepository extends JpaRepository<UserEnquiry, Long> {

    Optional<UserEnquiry> findByRefId(String refId);

    List<UserEnquiry> findByUserUsernameOrderByCreatedAtDesc(String username);

    List<UserEnquiry> findByBranchIdOrderByCreatedAtDesc(Long branchId);

    List<UserEnquiry> findByStatusOrderByCreatedAtDesc(EnquiryStatus status);

    List<UserEnquiry> findAllByOrderByCreatedAtDesc();
}
