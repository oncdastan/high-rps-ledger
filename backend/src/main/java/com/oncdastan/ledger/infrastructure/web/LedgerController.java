package com.oncdastan.ledger.infrastructure.web;

import com.oncdastan.ledger.application.ports.GetAccountUseCase;
import com.oncdastan.ledger.application.service.DuplicateTransferRequestException;
import com.oncdastan.ledger.application.service.TransferMoneyOrchestrationService;
import com.oncdastan.ledger.domain.model.Account;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class LedgerController {

    private final TransferMoneyOrchestrationService transferMoneyOrchestrationService;
    private final GetAccountUseCase getAccountUseCase;

    public LedgerController(TransferMoneyOrchestrationService transferMoneyOrchestrationService,
            GetAccountUseCase getAccountUseCase) {
        this.transferMoneyOrchestrationService = transferMoneyOrchestrationService;
        this.getAccountUseCase = getAccountUseCase;
    }

    @PostMapping("/transfers")
    public ResponseEntity<?> transfer(
            @RequestBody TransferRequest request,
            @RequestHeader(name = "X-Request-Id", required = false) UUID requestIdHeader) {
        UUID requestId = requestIdHeader != null ? requestIdHeader : UUID.randomUUID();
        try {
            transferMoneyOrchestrationService.transfer(
                    requestId,
                    request.fromAccountId(),
                    request.toAccountId(),
                    request.amount());
            return ResponseEntity.ok(Map.of("requestId", requestId, "status", "COMPLETED"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "requestId", requestId,
                    "error", e.getMessage()));
        } catch (DuplicateTransferRequestException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "requestId", requestId,
                    "error", e.getMessage()));
        } catch (OptimisticLockingFailureException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "requestId", requestId,
                    "error", "Concurrent update conflict. Retry the request."));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of(
                    "requestId", requestId,
                    "error", e.getMessage()));
        }
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<?> getAccount(@PathVariable UUID id) {
        return getAccountUseCase.getAccount(id) // Call the Use Case
                .map(LedgerController::toBalanceResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private static Map<String, Object> toBalanceResponse(Account account) {
        return Map.of(
                "id", account.getId(),
                "ownerName", account.getOwnerName(),
                "balance", account.getBalance());
    }

    public record TransferRequest(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
    }
}
