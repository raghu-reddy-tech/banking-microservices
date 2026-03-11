package com.banking.account.service.impl;

import com.banking.account.client.CustomerServiceClient;
import com.banking.account.dto.AccountResponseDTO;
import com.banking.account.dto.CreateAccountRequestDTO;
import com.banking.account.dto.CustomerDetailsDTO;
import com.banking.account.dto.TransactionRequestDTO;
import com.banking.account.entity.Account;
import com.banking.account.exception.AccountNotFoundException;
import com.banking.account.exception.InsufficientFundsException;
import com.banking.account.exception.InvalidCustomerException;
import com.banking.account.repository.AccountRepository;
import com.banking.account.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository accountRepository;
    private final CustomerServiceClient customerServiceClient;

    // -----------------------------------------------------------------------
    // Create Account
    // -----------------------------------------------------------------------

    @Override
    public AccountResponseDTO createAccount(CreateAccountRequestDTO requestDTO) {
        logger.info("Creating account for customerId={}", requestDTO.getCustomerId());

        CustomerDetailsDTO customer = validateCustomer(requestDTO.getCustomerId());

        Account account = Account.builder()
                .customerId(requestDTO.getCustomerId())
                .accountNumber(generateAccountNumber())
                .accountType(requestDTO.getAccountType())
                .balance(requestDTO.getInitialBalance())
                .build();

        Account saved = accountRepository.save(account);
        logger.info("Account created: id={}, accountNumber={}", saved.getId(), saved.getAccountNumber());
        return mapToResponseDTO(saved, customer);
    }

    // -----------------------------------------------------------------------
    // Deposit
    // -----------------------------------------------------------------------

    @Override
    public AccountResponseDTO deposit(Long accountId, TransactionRequestDTO requestDTO) {
        logger.info("Deposit request: accountId={}, customerId={}, amount={}",
                accountId, requestDTO.getCustomerId(), requestDTO.getAmount());

        // Validate customer before any money movement
        CustomerDetailsDTO customer = validateCustomer(requestDTO.getCustomerId());

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // Confirm the account belongs to the requesting customer
        if (!account.getCustomerId().equals(requestDTO.getCustomerId())) {
            throw new InvalidCustomerException(
                    "Account " + accountId + " does not belong to customer " + requestDTO.getCustomerId());
        }

        BigDecimal newBalance = account.getBalance().add(requestDTO.getAmount());
        account.setBalance(newBalance);
        Account updated = accountRepository.save(account);

        logger.info("Deposit successful: accountId={}, newBalance={}", accountId, newBalance);
        return mapToResponseDTO(updated, customer);
    }

    // -----------------------------------------------------------------------
    // Withdraw
    // -----------------------------------------------------------------------

    @Override
    public AccountResponseDTO withdraw(Long accountId, TransactionRequestDTO requestDTO) {
        logger.info("Withdrawal request: accountId={}, customerId={}, amount={}",
                accountId, requestDTO.getCustomerId(), requestDTO.getAmount());

        // Validate customer before any money movement
        CustomerDetailsDTO customer = validateCustomer(requestDTO.getCustomerId());

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // Confirm the account belongs to the requesting customer
        if (!account.getCustomerId().equals(requestDTO.getCustomerId())) {
            throw new InvalidCustomerException(
                    "Account " + accountId + " does not belong to customer " + requestDTO.getCustomerId());
        }

        // Sufficient funds check
        if (account.getBalance().compareTo(requestDTO.getAmount()) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Available balance: " + account.getBalance() +
                    ", requested: " + requestDTO.getAmount());
        }

        BigDecimal newBalance = account.getBalance().subtract(requestDTO.getAmount());
        account.setBalance(newBalance);
        Account updated = accountRepository.save(account);

        logger.info("Withdrawal successful: accountId={}, newBalance={}", accountId, newBalance);
        return mapToResponseDTO(updated, customer);
    }

    // -----------------------------------------------------------------------
    // Get Account Details (includes customer info)
    // -----------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountDetails(Long accountId) {
        logger.info("Fetching account details for id={}", accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        // Try to enrich with customer details; proceed even if Customer Service is down
        CustomerDetailsDTO customer = null;
        try {
            customer = customerServiceClient.getCustomerById(account.getCustomerId());
        } catch (Exception e) {
            logger.warn("Could not fetch customer details for customerId={}: {}",
                    account.getCustomerId(), e.getMessage());
        }

        return mapToResponseDTO(account, customer);
    }

    // -----------------------------------------------------------------------
    // Delete by account ID
    // -----------------------------------------------------------------------

    @Override
    public void deleteAccount(Long accountId) {
        logger.info("Deleting account id={}", accountId);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        accountRepository.delete(account);
        logger.info("Account deleted: id={}", accountId);
    }

    // -----------------------------------------------------------------------
    // Delete all accounts for a customer (called during customer deletion)
    // -----------------------------------------------------------------------

    @Override
    public void deleteAccountsByCustomerId(Long customerId) {
        logger.info("Deleting all accounts for customerId={}", customerId);
        accountRepository.deleteByCustomerId(customerId);
        logger.info("All accounts deleted for customerId={}", customerId);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Calls Customer Service to verify the customer exists.
     * Throws {@link InvalidCustomerException} when the customer is not found.
     */
    private CustomerDetailsDTO validateCustomer(Long customerId) {
        CustomerDetailsDTO customer = customerServiceClient.getCustomerById(customerId);
        if (customer == null || customer.getId() == null) {
            throw new InvalidCustomerException(customerId);
        }
        return customer;
    }

    private String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private AccountResponseDTO mapToResponseDTO(Account account, CustomerDetailsDTO customer) {
        return AccountResponseDTO.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .customerId(account.getCustomerId())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .customerDetails(customer)
                .build();
    }
}
