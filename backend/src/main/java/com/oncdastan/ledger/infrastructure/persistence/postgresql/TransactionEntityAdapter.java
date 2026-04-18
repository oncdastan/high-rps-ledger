package com.oncdastan.ledger.infrastructure.persistence.postgresql;

import com.oncdastan.ledger.application.ports.TransactionRepository;
import com.oncdastan.ledger.domain.model.Transaction;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TransactionEntityAdapter implements TransactionRepository {

    private final TransactionEntityRepository transactionEntityRepository;
    private final PostgresLedgerMapper mapper;

    public TransactionEntityAdapter(TransactionEntityRepository transactionEntityRepository,
            PostgresLedgerMapper mapper) {
        this.transactionEntityRepository = transactionEntityRepository;
        this.mapper = mapper;
    }

    @Override
    public void save(Transaction transactionModel) {
        // 1. Translate the Brain's version (Model) to the Database's version (Entity)
        TransactionEntity entity = mapper.toEntity(transactionModel);

        // 2. Use the JPA tool to save it to Postgres
        transactionEntityRepository.save(entity);
    }

    @Override
    public boolean existsByRequestId(UUID requestId) {
        return requestId != null && transactionEntityRepository.existsByRequestId(requestId);
    }
}