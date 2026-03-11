package com.banking.customer.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Fallback implementation for AccountServiceClient.
 * Called when the Account Service is unavailable or returns an error.
 */
@Component
public class AccountServiceClientFallback implements AccountServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceClientFallback.class);

    @Override
    public ResponseEntity<Void> deleteAccountsByCustomerId(Long customerId) {
        logger.warn("Account Service is unavailable. Could not delete accounts for customerId={}. " +
                "Accounts may need manual cleanup.", customerId);
        // Return OK so customer deletion still proceeds; account cleanup can be retried later.
        return ResponseEntity.ok().build();
    }
}
