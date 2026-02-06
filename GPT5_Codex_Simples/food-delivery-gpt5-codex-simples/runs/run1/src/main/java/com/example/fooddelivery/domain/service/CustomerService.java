package com.example.fooddelivery.domain.service;

import com.example.fooddelivery.api.dto.request.CustomerCreateRequest;
import com.example.fooddelivery.api.dto.response.CustomerResponse;
import com.example.fooddelivery.api.mapper.CustomerMapper;
import com.example.fooddelivery.domain.model.Customer;
import com.example.fooddelivery.domain.repository.CustomerRepository;
import com.example.fooddelivery.domain.service.exception.BusinessException;
import com.example.fooddelivery.domain.service.exception.ResourceNotFoundException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Transactional
    public CustomerResponse create(CustomerCreateRequest request) {
        customerRepository.findByEmail(request.email())
                .ifPresent(existing -> {
                    throw new BusinessException("Email já cadastrado para outro cliente");
                });

        Customer customer = customerMapper.toEntity(request);
        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return customerMapper.toResponse(fetchEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> listAll() {
        return customerRepository.findAll().stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Customer fetchEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
    }

    @Transactional
    public void update(Customer customer) {
        customerRepository.save(customer);
    }
}
