package com.bank.service;

import com.bank.dto.EnquiryRequest;
import com.bank.dto.EnquiryResponse;
import com.bank.dto.ResolveTicketRequest;
import com.bank.dto.TicketResponse;
import com.bank.enums.EnquiryStatus;
import com.bank.enums.Role;
import com.bank.enums.TicketPriority;
import com.bank.enums.TicketStatus;
import com.bank.model.StaffTicket;
import com.bank.model.User;
import com.bank.model.UserEnquiry;
import com.bank.repository.StaffTicketRepository;
import com.bank.repository.UserEnquiryRepository;
import com.bank.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnquiryTicketService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final UserEnquiryRepository userEnquiryRepository;
    private final StaffTicketRepository staffTicketRepository;

    public EnquiryTicketService(
            UserRepository userRepository,
            UserEnquiryRepository userEnquiryRepository,
            StaffTicketRepository staffTicketRepository
    ) {
        this.userRepository = userRepository;
        this.userEnquiryRepository = userEnquiryRepository;
        this.staffTicketRepository = staffTicketRepository;
    }

    /**
     * Creates a customer enquiry and immediately opens a staff ticket for branch servicing.
     */
    @Transactional
    public EnquiryResponse create(String username, EnquiryRequest request) {
        User user = getUser(username);
        UserEnquiry enquiry = userEnquiryRepository.save(new UserEnquiry(
                user,
                request.type(),
                request.description(),
                "ENQ" + RANDOM.nextLong(10000000L, 99999999L),
                user.getBranch()
        ));
        staffTicketRepository.save(new StaffTicket(enquiry, TicketPriority.MEDIUM));
        return EnquiryResponse.from(enquiry);
    }

    /**
     * Returns the current customer's enquiries ordered from newest to oldest.
     */
    @Transactional(readOnly = true)
    public List<EnquiryResponse> own(String username) {
        return userEnquiryRepository.findByUserUsernameOrderByCreatedAtDesc(username).stream()
                .map(EnquiryResponse::from)
                .toList();
    }

    /**
     * Returns the ticket queue visible to the caller, restricted to branch scope for non-admin roles.
     */
    @Transactional(readOnly = true)
    public List<TicketResponse> tickets(String username) {
        User user = getUser(username);
        List<StaffTicket> tickets = user.getRole() == Role.ADMIN
                ? staffTicketRepository.findAllByOrderByCreatedAtDesc()
                : staffTicketRepository.findByEnquiryBranchIdOrderByCreatedAtDesc(user.getBranch().getId());
        return tickets.stream().map(TicketResponse::from).toList();
    }

    /**
     * Assigns an open ticket to the requesting staff member after branch validation.
     */
    @Transactional
    public TicketResponse assign(Long ticketId, String username) {
        User staff = getUser(username);
        StaffTicket ticket = staffTicketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));
        if (ticket.getAssignedStaff() != null) {
            throw new IllegalStateException("Ticket already assigned");
        }
        assertSameBranchOrAdmin(staff, ticket);
        ticket.setAssignedStaff(staff);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.getEnquiry().setStatus(EnquiryStatus.ASSIGNED);
        return TicketResponse.from(ticket);
    }

    /**
     * Resolves a ticket, but only if the caller is the staff member currently assigned to it.
     */
    @Transactional
    public TicketResponse resolve(Long ticketId, String username, ResolveTicketRequest request) {
        User staff = getUser(username);
        StaffTicket ticket = staffTicketRepository.findById(ticketId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));
        if (ticket.getAssignedStaff() == null || !ticket.getAssignedStaff().getId().equals(staff.getId())) {
            throw new AccessDeniedException("Only assigned staff can resolve this ticket");
        }
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setResolvedAt(Instant.now());
        ticket.getEnquiry().setStatus(EnquiryStatus.RESOLVED);
        ticket.getEnquiry().setComments(request.comments());
        return TicketResponse.from(ticket);
    }

    /**
     * Enforces branch ownership for ticket operations unless the caller is an admin.
     */
    private void assertSameBranchOrAdmin(User user, StaffTicket ticket) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        Long userBranch = user.getBranch() != null ? user.getBranch().getId() : null;
        Long ticketBranch = ticket.getEnquiry().getBranch() != null ? ticket.getEnquiry().getBranch().getId() : null;
        if (userBranch == null || !userBranch.equals(ticketBranch)) {
            throw new AccessDeniedException("Branch access denied");
        }
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
}
