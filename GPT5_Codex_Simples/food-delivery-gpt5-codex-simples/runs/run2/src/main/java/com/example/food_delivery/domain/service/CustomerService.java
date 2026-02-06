package com.example.food_delivery.domain.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.repository.CustomerRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public Customer create(Customer customer) {
        customerRepository.findByEmail(customer.getEmail())
                .ifPresent(existing -> {
                    throw new BusinessException("Já existe um cliente cadastrado com este e-mail");
                });
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Transactional
    public void updateLoyaltyData(Customer customer) {
        customer.touch();
        customerRepository.save(customer);
    }
}
