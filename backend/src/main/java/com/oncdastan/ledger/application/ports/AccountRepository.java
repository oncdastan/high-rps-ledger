package com.oncdastan.ledger.application.ports;

import com.oncdastan.ledger.domain.model.Account;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Optional<Account> findById(UUID id);

    void save(Account account);
}
