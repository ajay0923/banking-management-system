package com.bank.dto;

import com.bank.enums.CardStatus;
import com.bank.enums.CardType;
import com.bank.model.UserCard;
import java.time.Instant;

public record CardResponse(
        Long id,
        String maskedNumber,
        CardType cardType,
        CardStatus status,
        Instant issuedAt,
        Instant expire,
        String accountNumber,
        String ownerName,
        Instant requestedAt
) {
    public static CardResponse from(UserCard card) {
        return new CardResponse(
                card.getId(),
                "XXXX XXXX XXXX " + card.getLastFourDigits(),
                card.getCardType(),
                card.getStatus(),
                card.getIssuedAt(),
                card.getExpire(),
                card.getAccount() != null ? card.getAccount().getAccountNumber() : null,
                card.getUser() != null ? card.getUser().getName() : null,
                card.getCreatedAt()
        );
    }
}
