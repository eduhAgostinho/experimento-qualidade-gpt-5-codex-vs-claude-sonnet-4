package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.Customer;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Customer entity
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds a customer by email
     * @param email The customer email
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Finds customers by loyalty tier
     * @param loyaltyTier The loyalty tier
     * @return List of customers with the specified loyalty tier
     */
    List<Customer> findByLoyaltyTier(LoyaltyTier loyaltyTier);

    /**
     * Finds customers with loyalty points greater than or equal to the specified amount
     * @param points Minimum loyalty points
     * @return List of customers
     */
    @Query("SELECT c FROM Customer c WHERE c.loyaltyPoints >= :points")
    List<Customer> findByLoyaltyPointsGreaterThanEqual(@Param("points") java.math.BigDecimal points);

    /**
     * Checks if a customer exists by email
     * @param email The customer email
     * @return true if customer exists, false otherwise
     */
    boolean existsByEmail(String email);
}