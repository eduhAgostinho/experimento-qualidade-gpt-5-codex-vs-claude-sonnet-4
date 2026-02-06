package com.example.food_delivery.repository;

import com.example.food_delivery.entity.Customer;
import com.example.food_delivery.enums.CustomerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByEmail(String email);
    
    List<Customer> findByCustomerType(CustomerType customerType);
    
    boolean existsByEmail(String email);
}