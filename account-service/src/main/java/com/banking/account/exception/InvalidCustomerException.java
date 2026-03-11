package com.banking.account.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class InvalidCustomerException extends RuntimeException {
    public InvalidCustomerException(Long customerId) {
        super("Customer validation failed: no customer found with id " + customerId +
              ". Transaction rejected.");
    }
    public InvalidCustomerException(String message) {
        super(message);
    }
}
