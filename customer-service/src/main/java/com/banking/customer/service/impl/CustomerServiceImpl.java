package com.banking.customer.service.impl;

import com.banking.customer.client.AccountServiceClient;
import com.banking.customer.dto.CustomerRequestDTO;
import com.banking.customer.dto.CustomerResponseDTO;
import com.banking.customer.entity.Customer;
import com.banking.customer.exception.CustomerAlreadyExistsException;
import com.banking.customer.exception.CustomerNotFoundException;
import com.banking.customer.repository.CustomerRepository;
import com.banking.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final AccountServiceClient accountServiceClient;

    // -----------------------------------------------------------------------
    // Create
    // -----------------------------------------------------------------------

    @Override
    public CustomerResponseDTO addCustomer(CustomerRequestDTO requestDTO) {
        logger.info("Adding new customer with email: {}", requestDTO.getEmail());

        if (customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new CustomerAlreadyExistsException("email", requestDTO.getEmail());
        }

        Customer customer = mapToEntity(requestDTO);
        Customer saved = customerRepository.save(customer);
        logger.info("Customer created with id: {}", saved.getId());
        return mapToResponseDTO(saved);
    }

    // -----------------------------------------------------------------------
    // Read
    // -----------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {
        logger.info("Fetching all customers");
        return customerRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        logger.info("Fetching customer with id: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return mapToResponseDTO(customer);
    }

    // -----------------------------------------------------------------------
    // Update
    // -----------------------------------------------------------------------

    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO) {
        logger.info("Updating customer with id: {}", id);

        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));

        // If email changed, ensure no duplicate
        if (!existing.getEmail().equalsIgnoreCase(requestDTO.getEmail())
                && customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new CustomerAlreadyExistsException("email", requestDTO.getEmail());
        }

        existing.setFirstName(requestDTO.getFirstName());
        existing.setLastName(requestDTO.getLastName());
        existing.setEmail(requestDTO.getEmail());
        existing.setPhone(requestDTO.getPhone());
        existing.setAddress(requestDTO.getAddress());

        Customer updated = customerRepository.save(existing);
        logger.info("Customer updated: id={}", updated.getId());
        return mapToResponseDTO(updated);
    }

    // -----------------------------------------------------------------------
    // Delete (cascade to Account Service)
    // -----------------------------------------------------------------------

    @Override
    public void deleteCustomer(Long id) {
        logger.info("Deleting customer with id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));

        // Cascade: ask Account Service to delete associated accounts first
        logger.info("Requesting Account Service to delete accounts for customerId={}", id);
        accountServiceClient.deleteAccountsByCustomerId(id);

        customerRepository.delete(customer);
        logger.info("Customer deleted: id={}", id);
    }

    // -----------------------------------------------------------------------
    // Mapping helpers
    // -----------------------------------------------------------------------

    private Customer mapToEntity(CustomerRequestDTO dto) {
        return Customer.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();
    }

    private CustomerResponseDTO mapToResponseDTO(Customer customer) {
        return CustomerResponseDTO.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
