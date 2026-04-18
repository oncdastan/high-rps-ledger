package com.oncdastan.ledger.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED
    }

    private final UUID id;
    private final UUID fromAccountId;
    private final UUID toAccountId;
    private final BigDecimal amount;
    private final TransactionStatus status;
    private final LocalDateTime timestamp;
    private final String failureReason;
    private final UUID requestId;

    public Transaction(UUID id, UUID fromAccountId, UUID toAccountId, BigDecimal amount, TransactionStatus status,
            LocalDateTime timestamp) {
        this(id, fromAccountId, toAccountId, amount, status, timestamp, null, null);
    }

    public Transaction(UUID id, UUID fromAccountId, UUID toAccountId, BigDecimal amount, TransactionStatus status,
            LocalDateTime timestamp, String failureReason, UUID requestId) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.status = status;
        this.timestamp = timestamp;
        this.failureReason = failureReason;
        this.requestId = requestId;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public UUID getFromAccountId() {
        return fromAccountId;
    }

    public UUID getToAccountId() {
        return toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public UUID getRequestId() {
        return requestId;
    }
}