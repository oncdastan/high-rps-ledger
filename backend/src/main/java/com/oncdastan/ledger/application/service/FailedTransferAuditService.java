package com.oncdastan.ledger.application.service;

import com.oncdastan.ledger.application.ports.TransactionRepository;
import com.oncdastan.ledger.domain.model.Transaction;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class FailedTransferAuditService {

    private final TransactionRepository transactionRepository;

    public FailedTransferAuditService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void logFailed(UUID transactionId, UUID requestId, UUID fromAccountId, UUID toAccountId, BigDecimal amount,
            String failureReason) {
        Transaction failed = new Transaction(
                transactionId,
                fromAccountId,
                toAccountId,
                amount,
                Transaction.TransactionStatus.FAILED,
                LocalDateTime.now(),
                normalizeFailureReason(failureReason),
                requestId);
        transactionRepository.save(failed);
    }

    private String normalizeFailureReason(String failureReason) {
        if (failureReason == null) {
            return "Unknown failure";
        }
        return failureReason.length() > 500 ? failureReason.substring(0, 500) : failureReason;
    }
}
