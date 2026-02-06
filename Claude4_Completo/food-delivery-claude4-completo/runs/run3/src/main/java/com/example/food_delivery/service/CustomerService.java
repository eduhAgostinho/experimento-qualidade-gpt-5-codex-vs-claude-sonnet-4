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

import java.util.List;

/**
 * Service para gerenciamento de clientes
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * Cria um novo cliente
     */
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        log.info("Criando cliente com email: {}", request.getEmail());
        
        // Verifica se email já existe
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Já existe um cliente cadastrado com este email");
        }

        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .build();

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Cliente criado com sucesso. ID: {}", savedCustomer.getId());
        
        return mapToResponse(savedCustomer);
    }

    /**
     * Busca cliente por ID
     */
    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        log.debug("Buscando cliente por ID: {}", id);
        
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));
        
        return mapToResponse(customer);
    }

    /**
     * Lista todos os clientes com paginação
     */
    @Transactional(readOnly = true)
    public Page<CustomerResponse> findAll(Pageable pageable) {
        log.debug("Listando clientes com paginação: {}", pageable);
        
        return customerRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    /**
     * Busca cliente por email
     */
    @Transactional(readOnly = true)
    public CustomerResponse findByEmail(String email) {
        log.debug("Buscando cliente por email: {}", email);
        
        Customer customer = customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "email", email));
        
        return mapToResponse(customer);
    }

    /**
     * Busca entidade cliente por ID (para uso interno)
     */
    @Transactional(readOnly = true)
    public Customer findEntityById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));
    }

    /**
     * Mapeia entidade para DTO de resposta
     */
    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .address(customer.getAddress())
                .loyaltyTier(customer.getLoyaltyTier())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}