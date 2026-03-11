package com.banking.account.controller;

import com.banking.account.dto.AccountResponseDTO;
import com.banking.account.dto.CreateAccountRequestDTO;
import com.banking.account.dto.TransactionRequestDTO;
import com.banking.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Account Management operations.
 * All routes are prefixed with /api/accounts.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /**
     * POST /api/accounts
     * Create a new account for a customer.
     */
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount(
            @Valid @RequestBody CreateAccountRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(requestDTO));
    }

    /**
     * POST /api/accounts/{accountId}/deposit
     * Add money to account.
     * Validates customer details in the request before proceeding.
     */
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<AccountResponseDTO> deposit(
            @PathVariable Long accountId,
            @Valid @RequestBody TransactionRequestDTO requestDTO) {
        return ResponseEntity.ok(accountService.deposit(accountId, requestDTO));
    }

    /**
     * POST /api/accounts/{accountId}/withdraw
     * Withdraw money from account.
     * Validates customer details in the request before proceeding.
     */
    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<AccountResponseDTO> withdraw(
            @PathVariable Long accountId,
            @Valid @RequestBody TransactionRequestDTO requestDTO) {
        return ResponseEntity.ok(accountService.withdraw(accountId, requestDTO));
    }

    /**
     * GET /api/accounts/{accountId}
     * Get account details including related customer information.
     */
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponseDTO> getAccountDetails(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.getAccountDetails(accountId));
    }

    /**
     * DELETE /api/accounts/{accountId}
     * Delete a specific account by ID.
     */
    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/accounts/customer/{customerId}
     * Delete ALL accounts belonging to a customer.
     * Called internally by Customer Service during customer deletion cascade.
     */
    @DeleteMapping("/customer/{customerId}")
    public ResponseEntity<Void> deleteAccountsByCustomerId(@PathVariable Long customerId) {
        accountService.deleteAccountsByCustomerId(customerId);
        return ResponseEntity.noContent().build();
    }
}
