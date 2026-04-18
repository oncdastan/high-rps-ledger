package com.oncdastan.ledger.domain.service;

import com.oncdastan.ledger.domain.model.Account;

import java.math.BigDecimal;

/**
 * Pure domain logic for applying a money transfer.
 */
public class TransferMoneyService {

        public void applyTransfer(Account from, Account to, BigDecimal amount) {
                from.withdraw(amount);
                to.deposit(amount);
        }
}
