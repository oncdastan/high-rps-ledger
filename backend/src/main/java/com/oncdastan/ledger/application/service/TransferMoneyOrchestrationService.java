package com.oncdastan.ledger.application.service;

import com.oncdastan.ledger.application.ports.AccountRepository;
import com.oncdastan.ledger.application.ports.TransactionRepository;
import com.oncdastan.ledger.domain.model.Account;
import com.oncdastan.ledger.domain.model.Transaction;
import com.oncdastan.ledger.domain.service.TransferMoneyService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class TransferMoneyOrchestrationService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransferMoneyService transferMoneyService;
    private final FailedTransferAuditService failedTransferAuditService;

    public TransferMoneyOrchestrationService(AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            TransferMoneyService transferMoneyService,
            FailedTransferAuditService failedTransferAuditService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transferMoneyService = transferMoneyService;
        this.failedTransferAuditService = failedTransferAuditService;
    }

    @Transactional(rollbackFor = Exception.class)
    public void transfer(UUID requestId, UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
        if (transactionRepository.existsByRequestId(requestId)) {
            throw new DuplicateTransferRequestException(requestId);
        }

        UUID transactionId = UUID.randomUUID();
        try {
            Account from = accountRepository.findById(fromAccountId)
                    .orElseThrow(() -> new IllegalArgumentException("From account not found: " + fromAccountId));
            Account to = accountRepository.findById(toAccountId)
                    .orElseThrow(() -> new IllegalArgumentException("To account not found: " + toAccountId));

            transferMoneyService.applyTransfer(from, to, amount);
            accountRepository.save(from);
            accountRepository.save(to);

            Transaction completed = new Transaction(
                    transactionId,
                    fromAccountId,
                    toAccountId,
                    amount,
                    Transaction.TransactionStatus.COMPLETED,
                    LocalDateTime.now(),
                    null,
                    requestId);
            transactionRepository.save(completed);
        } catch (RuntimeException ex) {
            safelyAuditFailure(transactionId, requestId, fromAccountId, toAccountId, amount, ex);
            throw ex;
        } catch (Exception ex) {
            safelyAuditFailure(transactionId, requestId, fromAccountId, toAccountId, amount, ex);
            throw new IllegalStateException("Transfer failed", ex);
        }
    }

    private void safelyAuditFailure(UUID transactionId, UUID requestId, UUID fromAccountId, UUID toAccountId,
            BigDecimal amount, Exception originalError) {
        try {
            failedTransferAuditService.logFailed(
                    transactionId,
                    requestId,
                    fromAccountId,
                    toAccountId,
                    amount,
                    originalError.getMessage());
        } catch (Exception auditError) {
            originalError.addSuppressed(auditError);
        }
    }
}
