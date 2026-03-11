package com.banking.account.client;

import com.banking.account.dto.CustomerDetailsDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback for CustomerServiceClient.
 * Returns null when Customer Service is unreachable; callers should treat null as invalid customer.
 */
@Component
public class CustomerServiceClientFallback implements CustomerServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceClientFallback.class);

    @Override
    public CustomerDetailsDTO getCustomerById(Long id) {
        logger.warn("Customer Service unavailable when fetching customerId={}. " +
                "Returning null — transaction will be rejected.", id);
        return null;
    }
}
