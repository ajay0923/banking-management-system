package com.bank.controller;

import com.bank.dto.EnquiryRequest;
import com.bank.dto.EnquiryResponse;
import com.bank.dto.ResolveTicketRequest;
import com.bank.dto.TicketResponse;
import com.bank.service.EnquiryTicketService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EnquiryController {

    private final EnquiryTicketService enquiryTicketService;

    public EnquiryController(EnquiryTicketService enquiryTicketService) {
        this.enquiryTicketService = enquiryTicketService;
    }

    @PostMapping("/users/enquiries")
    @PreAuthorize("hasRole('USER')")
    public EnquiryResponse create(@Valid @RequestBody EnquiryRequest request, Principal principal) {
        return enquiryTicketService.create(principal.getName(), request);
    }

    @GetMapping("/users/enquiries")
    @PreAuthorize("hasRole('USER')")
    public List<EnquiryResponse> own(Principal principal) {
        return enquiryTicketService.own(principal.getName());
    }

    @GetMapping("/staff/tickets")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public List<TicketResponse> tickets(Principal principal) {
        return enquiryTicketService.tickets(principal.getName());
    }

    @PostMapping("/staff/tickets/{ticketId}/assign")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public TicketResponse assign(@PathVariable Long ticketId, Principal principal) {
        return enquiryTicketService.assign(ticketId, principal.getName());
    }

    @PostMapping("/staff/tickets/{ticketId}/resolve")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public TicketResponse resolve(
            @PathVariable Long ticketId,
            @Valid @RequestBody ResolveTicketRequest request,
            Principal principal
    ) {
        return enquiryTicketService.resolve(ticketId, principal.getName(), request);
    }
}
