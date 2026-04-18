package com.oncdastan.ledger.config;

import com.oncdastan.ledger.application.ports.AccountRepository;
import com.oncdastan.ledger.application.ports.GetAccountUseCase;
import com.oncdastan.ledger.application.ports.TransactionRepository;
import com.oncdastan.ledger.application.service.FailedTransferAuditService;
import com.oncdastan.ledger.application.service.TransferMoneyOrchestrationService;
import com.oncdastan.ledger.domain.service.GetAccountService;
import com.oncdastan.ledger.domain.service.TransferMoneyService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LedgerConfig {

    @Bean
    public TransferMoneyService transferMoneyService() {
        return new TransferMoneyService();
    }

    @Bean
    public FailedTransferAuditService failedTransferAuditService(TransactionRepository transactionRepository) {
        return new FailedTransferAuditService(transactionRepository);
    }

    @Bean
    public TransferMoneyOrchestrationService transferMoneyOrchestrationService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            TransferMoneyService transferMoneyService,
            FailedTransferAuditService failedTransferAuditService) {
        return new TransferMoneyOrchestrationService(
                accountRepository,
                transactionRepository,
                transferMoneyService,
                failedTransferAuditService);
    }

    @Bean
    public GetAccountUseCase getAccountUseCase(AccountRepository accountRepository) {
        return new GetAccountService(accountRepository);
    }
}
