package com.example.food_delivery.service.impl;

import com.example.food_delivery.domain.model.Customer;
import com.example.food_delivery.domain.repository.CustomerRepository;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.NotFoundException;
import com.example.food_delivery.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Customer createCustomer(Customer customer) {
        customerRepository.findByEmail(customer.getEmail())
                .ifPresent(existing -> {
                    throw new BusinessException("Já existe um cliente cadastrado com este e-mail");
                });
        return customerRepository.save(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }
}
