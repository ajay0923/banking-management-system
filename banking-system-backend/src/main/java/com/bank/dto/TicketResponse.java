package com.bank.dto;

import com.bank.enums.TicketPriority;
import com.bank.enums.TicketStatus;
import com.bank.model.StaffTicket;

public record TicketResponse(
        Long id,
        String enquiryRefId,
        String type,
        TicketStatus status,
        TicketPriority priority,
        String assignedStaff,
        String description,
        String comments
) {
    public static TicketResponse from(StaffTicket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getEnquiry().getRefId(),
                ticket.getEnquiry().getEnquiryType().name(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getAssignedStaff() != null ? ticket.getAssignedStaff().getUsername() : null,
                ticket.getEnquiry().getRequestDescription(),
                ticket.getEnquiry().getComments()
        );
    }
}
