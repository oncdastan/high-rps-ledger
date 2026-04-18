package com.oncdastan.ledger.infrastructure.persistence.postgresql;

import com.oncdastan.ledger.application.ports.AccountRepository;
import com.oncdastan.ledger.domain.model.Account;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccountEntityAdapter implements AccountRepository {

    private final AccountEntityRepository jpaAccountRepository;
    private final PostgresLedgerMapper mapper;

    public AccountEntityAdapter(AccountEntityRepository jpaAccountRepository, PostgresLedgerMapper mapper) {
        this.jpaAccountRepository = jpaAccountRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpaAccountRepository.findById(id)
                .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public void save(Account account) {
        AccountEntity entity = mapper.toEntity(account);
        jpaAccountRepository.save(entity);
    }
}