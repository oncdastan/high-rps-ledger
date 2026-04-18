package com.oncdastan.ledger.infrastructure.persistence.postgresql;

import com.oncdastan.ledger.domain.model.Account;
import com.oncdastan.ledger.domain.model.Transaction;
import org.springframework.stereotype.Component;

@Component
public class PostgresLedgerMapper {

    // --- Account Mapping ---

    public Account toDomain(AccountEntity accountEntity) {
        return new Account(
                accountEntity.getId(),
                accountEntity.getOwnerName(),
                accountEntity.getBalance(),
                accountEntity.getVersion());
    }

    public AccountEntity toEntity(Account accountModel) {
        return new AccountEntity(
                accountModel.getId(),
                accountModel.getOwnerName(),
                accountModel.getBalance(),
                accountModel.getVersion());
    }

    // --- Transaction Mapping ---

    public Transaction toDomain(TransactionEntity transactionEntity) {
        return new Transaction(
                transactionEntity.getId(),
                transactionEntity.getFromAccountId(),
                transactionEntity.getToAccountId(),
                transactionEntity.getAmount(),
                Transaction.TransactionStatus.valueOf(transactionEntity.getStatus().toUpperCase()),
                transactionEntity.getTimestamp(),
                transactionEntity.getFailureReason(),
                transactionEntity.getRequestId());
    }

    public TransactionEntity toEntity(Transaction transactionModel) {
        return new TransactionEntity(
                transactionModel.getId(),
                transactionModel.getFromAccountId(),
                transactionModel.getToAccountId(),
                transactionModel.getAmount(),
                transactionModel.getStatus().name(),
                transactionModel.getTimestamp(),
                transactionModel.getFailureReason(),
                transactionModel.getRequestId());
    }
}
