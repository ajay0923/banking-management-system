package com.bank.service;

import com.bank.dto.CardResponse;
import com.bank.enums.AccountStatus;
import com.bank.enums.CardStatus;
import com.bank.enums.Role;
import com.bank.model.Account;
import com.bank.model.User;
import com.bank.model.UserCard;
import com.bank.repository.AccountRepository;
import com.bank.repository.UserCardRepository;
import com.bank.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final UserCardRepository userCardRepository;
    private final CardCryptoService cardCryptoService;
    private final EmailService emailService;

    public CardService(
            UserRepository userRepository,
            AccountRepository accountRepository,
            UserCardRepository userCardRepository,
            CardCryptoService cardCryptoService,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.userCardRepository = userCardRepository;
        this.cardCryptoService = cardCryptoService;
        this.emailService = emailService;
    }

    /**
     * Returns the current user's debit cards ordered by newest request first.
     */
    @Transactional(readOnly = true)
    public List<CardResponse> ownCards(String username) {
        return userCardRepository.findByUserUsernameOrderByCreatedAtDesc(username).stream()
                .map(CardResponse::from)
                .toList();
    }

    /**
     * Returns card requests visible to the caller, globally for admin or branch-scoped otherwise.
     */
    @Transactional(readOnly = true)
    public List<CardResponse> branchCards(String username, CardStatus status) {
        User requester = getUser(username);
        List<UserCard> cards = requester.getRole() == Role.ADMIN
                ? userCardRepository.findAllByOrderByCreatedAtDesc()
                : userCardRepository.findByAccountBranchIdOrderByCreatedAtDesc(getRequiredBranchId(requester));
        return cards.stream()
                .filter(card -> status == null || card.getStatus() == status)
                .map(CardResponse::from)
                .toList();
    }

    /**
     * Creates a new debit card request for an active customer account when no active/pending card already exists.
     */
    @Transactional
    public CardResponse requestDebitCard(String username) {
        User user = getUser(username);
        Account account = accountRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Card can be requested only for active accounts");
        }
        userCardRepository.findFirstByAccountIdAndStatusInOrderByCreatedAtDesc(
                account.getId(),
                List.of(CardStatus.ACTIVE, CardStatus.PENDING_APPROVAL)
        ).ifPresent(card -> {
            throw new IllegalStateException("Only one active or pending debit card is allowed");
        });
        String rawCardNumber = "4" + RANDOM.nextLong(1_000_000_000_000_000L, 9_999_999_999_999_999L);
        rawCardNumber = rawCardNumber.substring(0, 16);
        UserCard card = userCardRepository.save(new UserCard(
                user,
                account,
                cardCryptoService.encryptCardNumber(rawCardNumber),
                rawCardNumber.substring(12),
                Instant.now().plus(4 * 365L, ChronoUnit.DAYS)
        ));
        emailService.sendTextEmail(user.getEmail(), "Debit card requested", "Your debit card request is pending staff approval.");
        return CardResponse.from(card);
    }

    /**
     * Approves a pending card request after enforcing branch visibility for non-admin approvers.
     */
    @Transactional
    public CardResponse approve(Long cardId, String staffUsername) {
        User approver = getUser(staffUsername);
        UserCard card = userCardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Card not found"));
        if (card.getStatus() != CardStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only pending card requests can be approved");
        }
        if (approver.getRole() != Role.ADMIN) {
            Long approverBranchId = getRequiredBranchId(approver);
            Long cardBranchId = card.getAccount() != null && card.getAccount().getBranch() != null
                    ? card.getAccount().getBranch().getId()
                    : null;
            if (cardBranchId == null || !approverBranchId.equals(cardBranchId)) {
                throw new org.springframework.security.access.AccessDeniedException("Branch access denied");
            }
        }
        card.setStatus(CardStatus.ACTIVE);
        card.setIssuedAt(Instant.now());
        if (card.getUser().getEmail() != null) {
            emailService.sendTextEmail(
                    card.getUser().getEmail(),
                    "Debit card approved",
                    "Your debit card ending " + card.getLastFourDigits() + " is active."
            );
        }
        return CardResponse.from(card);
    }

    /**
     * Allows a customer to block only their own card and records the deactivation timestamp.
     */
    @Transactional
    public CardResponse blockOwn(String username, Long cardId) {
        UserCard card = userCardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Card not found"));
        if (!card.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("Card not found");
        }
        card.setStatus(CardStatus.BLOCKED);
        card.setDeactivatedAt(Instant.now());
        emailService.sendTextEmail(card.getUser().getEmail(), "Debit card blocked", "Your debit card ending " + card.getLastFourDigits() + " was blocked.");
        return CardResponse.from(card);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private Long getRequiredBranchId(User user) {
        if (user.getBranch() == null) {
            throw new org.springframework.security.access.AccessDeniedException("Branch is not assigned");
        }
        return user.getBranch().getId();
    }
}
