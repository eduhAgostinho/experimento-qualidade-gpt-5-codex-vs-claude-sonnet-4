package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.Customer;
import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for Customer operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * Creates a new customer
     * @param request The create customer request
     * @return CustomerResponse with the created customer data
     * @throws BusinessException if email already exists
     */
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        log.info("Creating customer with email: {}", request.getEmail());
        
        // Check if email already exists
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Customer with email " + request.getEmail() + " already exists");
        }
        
        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();
        
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with ID: {}", savedCustomer.getId());
        
        return mapToCustomerResponse(savedCustomer);
    }

    /**
     * Finds a customer by ID
     * @param id The customer ID
     * @return CustomerResponse with the customer data
     * @throws ResourceNotFoundException if customer not found
     */
    @Transactional(readOnly = true)
    public CustomerResponse findCustomerById(Long id) {
        log.info("Finding customer by ID: {}", id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
        
        return mapToCustomerResponse(customer);
    }

    /**
     * Finds all customers with pagination
     * @param pageable Pagination information
     * @return Page of CustomerResponse
     */
    @Transactional(readOnly = true)
    public Page<CustomerResponse> findAllCustomers(Pageable pageable) {
        log.info("Finding all customers with pagination");
        
        return customerRepository.findAll(pageable)
                .map(this::mapToCustomerResponse);
    }

    /**
     * Finds a customer entity by ID (for internal use)
     * @param id The customer ID
     * @return Customer entity
     * @throws ResourceNotFoundException if customer not found
     */
    @Transactional(readOnly = true)
    public Customer findCustomerEntityById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));
    }

    /**
     * Updates customer loyalty points
     * @param customerId The customer ID
     * @param points Points to add
     * @return Updated CustomerResponse
     */
    public CustomerResponse addLoyaltyPoints(Long customerId, java.math.BigDecimal points) {
        log.info("Adding {} loyalty points to customer ID: {}", points, customerId);
        
        Customer customer = findCustomerEntityById(customerId);
        customer.addLoyaltyPoints(points);
        
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Loyalty points added successfully. New total: {}", savedCustomer.getLoyaltyPoints());
        
        return mapToCustomerResponse(savedCustomer);
    }

    /**
     * Uses customer loyalty points
     * @param customerId The customer ID
     * @param points Points to use
     * @return true if points were successfully used
     * @throws BusinessException if insufficient points
     */
    public boolean useLoyaltyPoints(Long customerId, java.math.BigDecimal points) {
        log.info("Using {} loyalty points from customer ID: {}", points, customerId);
        
        Customer customer = findCustomerEntityById(customerId);
        
        if (!customer.useLoyaltyPoints(points)) {
            throw new BusinessException("Insufficient loyalty points. Available: " + 
                customer.getLoyaltyPoints() + ", Required: " + points);
        }
        
        customerRepository.save(customer);
        log.info("Loyalty points used successfully. Remaining: {}", customer.getLoyaltyPoints());
        
        return true;
    }

    /**
     * Maps Customer entity to CustomerResponse DTO
     * @param customer The Customer entity
     * @return CustomerResponse DTO
     */
    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .loyaltyTier(customer.getLoyaltyTier())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}