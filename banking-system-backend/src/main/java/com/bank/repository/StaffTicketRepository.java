package com.bank.repository;

import com.bank.enums.TicketStatus;
import com.bank.model.StaffTicket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffTicketRepository extends JpaRepository<StaffTicket, Long> {

    List<StaffTicket> findByStatusOrderByCreatedAtDesc(TicketStatus status);

    List<StaffTicket> findByEnquiryBranchIdOrderByCreatedAtDesc(Long branchId);

    List<StaffTicket> findAllByOrderByCreatedAtDesc();
}
