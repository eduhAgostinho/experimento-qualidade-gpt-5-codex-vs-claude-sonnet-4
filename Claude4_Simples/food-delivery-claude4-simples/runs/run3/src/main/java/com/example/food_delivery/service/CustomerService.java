package com.example.food_delivery.service;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.entity.Customer;
import com.example.food_delivery.enums.LoyaltyLevel;
import com.example.food_delivery.mapper.CustomerMapper;
import com.example.food_delivery.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + request.getEmail() + " already exists");
        }
        
        Customer customer = customerMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toResponse(savedCustomer);
    }
    
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + id));
        return customerMapper.toResponse(customer);
    }
    
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    public void addLoyaltyPoints(Long customerId, Integer points) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + customerId));
        
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + points);
        
        // Update loyalty level based on points
        updateLoyaltyLevel(customer);
        
        customerRepository.save(customer);
    }
    
    private void updateLoyaltyLevel(Customer customer) {
        Integer points = customer.getLoyaltyPoints();
        
        if (points >= 1000) {
            customer.setLoyaltyLevel(LoyaltyLevel.VIP_PLUS);
        } else if (points >= 500) {
            customer.setLoyaltyLevel(LoyaltyLevel.VIP);
        } else {
            customer.setLoyaltyLevel(LoyaltyLevel.REGULAR);
        }
    }
}