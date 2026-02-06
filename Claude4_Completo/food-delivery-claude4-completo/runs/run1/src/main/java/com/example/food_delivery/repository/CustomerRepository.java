package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.Customer;
import com.example.food_delivery.domain.enums.CustomerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Customer entity
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Find customer by email
     * @param email customer email
     * @return optional customer
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Find customers by type
     * @param customerType customer type
     * @return list of customers
     */
    List<Customer> findByCustomerType(CustomerType customerType);

    /**
     * Check if email exists
     * @param email customer email
     * @return true if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find customers by name containing (case insensitive)
     * @param name name to search
     * @return list of customers
     */
    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Customer> findByNameContainingIgnoreCase(String name);
}