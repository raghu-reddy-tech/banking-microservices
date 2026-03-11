package com.banking.customer.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client used by Customer Service to communicate with Account Service.
 * When a customer is deleted, this client calls Account Service to cascade-delete
 * all accounts belonging to that customer.
 */
@FeignClient(name = "account-service", fallback = AccountServiceClientFallback.class)
public interface AccountServiceClient {

    @DeleteMapping("/api/accounts/customer/{customerId}")
    ResponseEntity<Void> deleteAccountsByCustomerId(@PathVariable("customerId") Long customerId);
}
