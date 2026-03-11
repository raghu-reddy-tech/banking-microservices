package com.banking.account.client;

import com.banking.account.dto.CustomerDetailsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client used by Account Service to validate customers via Customer Service.
 * Called before every deposit or withdrawal to ensure the customer exists and is valid.
 */
@FeignClient(name = "customer-service", fallback = CustomerServiceClientFallback.class)
public interface CustomerServiceClient {

    @GetMapping("/api/customers/{id}")
    CustomerDetailsDTO getCustomerById(@PathVariable("id") Long id);
}
