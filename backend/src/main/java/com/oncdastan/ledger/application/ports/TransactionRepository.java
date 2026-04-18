package com.oncdastan.ledger.application.ports;

import com.oncdastan.ledger.domain.model.Transaction;

import java.util.UUID;

public interface TransactionRepository {

    void save(Transaction transaction);

    boolean existsByRequestId(UUID requestId);
}
