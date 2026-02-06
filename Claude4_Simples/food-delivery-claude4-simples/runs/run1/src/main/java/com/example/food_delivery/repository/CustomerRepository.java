package com.example.food_delivery.repository;

import com.example.food_delivery.entity.Customer;
import com.example.food_delivery.enums.CustomerTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByEmail(String email);
    
    List<Customer> findByTier(CustomerTier tier);
    
    @Query("SELECT c FROM Customer c WHERE c.loyaltyPoints >= :minPoints")
    List<Customer> findCustomersWithMinimumLoyaltyPoints(Integer minPoints);
    
    boolean existsByEmail(String email);
}