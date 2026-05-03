package com.bank.controller;

import com.bank.dto.CardResponse;
import com.bank.enums.CardStatus;
import com.bank.service.CardService;
import java.security.Principal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/users/cards")
    @PreAuthorize("hasRole('USER')")
    public List<CardResponse> cards(Principal principal) {
        return cardService.ownCards(principal.getName());
    }

    @PostMapping("/users/cards/request")
    @PreAuthorize("hasRole('USER')")
    public CardResponse request(Principal principal) {
        return cardService.requestDebitCard(principal.getName());
    }

    @PostMapping("/users/cards/{cardId}/block")
    @PreAuthorize("hasRole('USER')")
    public CardResponse block(@PathVariable Long cardId, Principal principal) {
        return cardService.blockOwn(principal.getName(), cardId);
    }

    @GetMapping("/staff/cards")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public List<CardResponse> branchCards(
            Principal principal,
            @RequestParam(required = false) CardStatus status
    ) {
        return cardService.branchCards(principal.getName(), status);
    }

    @PostMapping("/staff/cards/{cardId}/approve")
    @PreAuthorize("hasAnyRole('STAFF', 'MANAGER', 'ADMIN')")
    public CardResponse approve(@PathVariable Long cardId, Principal principal) {
        return cardService.approve(cardId, principal.getName());
    }
}
