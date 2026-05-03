package com.bank.model;

import com.bank.enums.TransactionType;
import com.bank.enums.LedgerType;
import com.bank.enums.TransactionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
        name = "transactions",
        indexes = {
                @Index(name = "idx_transactions_reference_id", columnList = "reference_id"),
                @Index(name = "idx_transactions_from_account_id", columnList = "from_account_id"),
                @Index(name = "idx_transactions_to_account_id", columnList = "to_account_id")
        }
)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", length = 20)
    private LedgerType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private TransactionStatus status = TransactionStatus.SUCCESS;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_before_transaction", precision = 19, scale = 2)
    private BigDecimal balanceBeforeTransaction;

    @Column(name = "balance_after_transaction", precision = 19, scale = 2)
    private BigDecimal balanceAfterTransaction;

    @Column(name = "reference_id", unique = true, length = 60)
    private String referenceId;

    @Column(nullable = false)
    @CreationTimestamp
    private Instant timestamp;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by", nullable = false)
    private User performedBy;

    @Column(name = "target_account_number", length = 20)
    private String targetAccountNumber;

    @Column(length = 255)
    private String description;

    protected Transaction() {
    }

    public Transaction(
            Account account,
            TransactionType type,
            BigDecimal amount,
            User performedBy,
            String targetAccountNumber,
            String description
    ) {
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.performedBy = performedBy;
        this.targetAccountNumber = targetAccountNumber;
        this.description = description;
        this.timestamp = Instant.now();
        this.status = TransactionStatus.SUCCESS;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Account getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(Account fromAccount) {
        this.fromAccount = fromAccount;
    }

    public Account getToAccount() {
        return toAccount;
    }

    public void setToAccount(Account toAccount) {
        this.toAccount = toAccount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public LedgerType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(LedgerType transactionType) {
        this.transactionType = transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceBeforeTransaction() {
        return balanceBeforeTransaction;
    }

    public void setBalanceBeforeTransaction(BigDecimal balanceBeforeTransaction) {
        this.balanceBeforeTransaction = balanceBeforeTransaction;
    }

    public BigDecimal getBalanceAfterTransaction() {
        return balanceAfterTransaction;
    }

    public void setBalanceAfterTransaction(BigDecimal balanceAfterTransaction) {
        this.balanceAfterTransaction = balanceAfterTransaction;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public User getPerformedBy() {
        return performedBy;
    }

    public String getTargetAccountNumber() {
        return targetAccountNumber;
    }

    public String getDescription() {
        return description;
    }
}
