package com.example.food_delivery.service;

import com.example.food_delivery.dto.request.CreateCustomerRequest;
import com.example.food_delivery.dto.response.CustomerResponse;
import com.example.food_delivery.entity.Customer;
import com.example.food_delivery.mapper.EntityMapper;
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
    private final EntityMapper entityMapper;
    
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Cliente com este email já existe: " + request.getEmail());
        }
        
        Customer customer = entityMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);
        return entityMapper.toResponse(savedCustomer);
    }
    
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado com ID: " + id));
        return entityMapper.toResponse(customer);
    }
    
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(entityMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Customer findCustomerEntityById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado com ID: " + id));
    }
}