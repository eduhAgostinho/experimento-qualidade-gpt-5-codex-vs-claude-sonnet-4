package com.example.food_delivery.service;

import com.example.food_delivery.domain.customer.Customer;
import com.example.food_delivery.domain.customer.CustomerRepository;
import com.example.food_delivery.shared.exception.BusinessException;
import com.example.food_delivery.shared.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer create(Customer customer) {
        customerRepository.findByEmail(customer.getEmail()).ifPresent(existing -> {
            throw new BusinessException("Email already registered");
        });
        customerRepository.findByPhone(customer.getPhone()).ifPresent(existing -> {
            throw new BusinessException("Phone already registered");
        });
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public Customer get(UUID id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    @Transactional(readOnly = true)
    public List<Customer> listAll() {
        return customerRepository.findAll();
    }

    public void updateTier(Customer customer) {
        customerRepository.save(customer);
    }
}
