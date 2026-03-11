package com.banking.account.service;

import com.banking.account.dto.AccountResponseDTO;
import com.banking.account.dto.CreateAccountRequestDTO;
import com.banking.account.dto.TransactionRequestDTO;

public interface AccountService {

    AccountResponseDTO createAccount(CreateAccountRequestDTO requestDTO);

    AccountResponseDTO deposit(Long accountId, TransactionRequestDTO requestDTO);

    AccountResponseDTO withdraw(Long accountId, TransactionRequestDTO requestDTO);

    AccountResponseDTO getAccountDetails(Long accountId);

    void deleteAccount(Long accountId);

    void deleteAccountsByCustomerId(Long customerId);
}
