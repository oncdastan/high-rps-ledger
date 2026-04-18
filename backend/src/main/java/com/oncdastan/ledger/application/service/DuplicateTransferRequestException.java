package com.oncdastan.ledger.application.service;

import java.util.UUID;

public class DuplicateTransferRequestException extends RuntimeException {

    public DuplicateTransferRequestException(UUID requestId) {
        super("Duplicate transfer requestId: " + requestId);
    }
}
