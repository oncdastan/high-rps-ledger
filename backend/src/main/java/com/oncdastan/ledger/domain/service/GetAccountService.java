package com.oncdastan.ledger.domain.service;

import com.oncdastan.ledger.application.ports.AccountRepository;
import com.oncdastan.ledger.application.ports.GetAccountUseCase;
import com.oncdastan.ledger.domain.model.Account;
import java.util.Optional;
import java.util.UUID;

public class GetAccountService implements GetAccountUseCase {

    private final AccountRepository accountRepository;

    public GetAccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Optional<Account> getAccount(UUID id) {
        // Purist advantage: You can add read-side logic here later
        // (e.g., logging, security checks, or caching)
        return accountRepository.findById(id);
    }
}