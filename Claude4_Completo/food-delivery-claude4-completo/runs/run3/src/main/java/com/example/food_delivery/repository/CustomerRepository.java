package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository para entidade Customer
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Busca cliente por email
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Verifica se existe cliente com o email
     */
    boolean existsByEmail(String email);

    /**
     * Busca cliente por email ignorando case
     */
    Optional<Customer> findByEmailIgnoreCase(String email);

    /**
     * Busca clientes por nível de fidelidade
     */
    @Query("SELECT c FROM Customer c WHERE c.loyaltyTier = :loyaltyTier")
    java.util.List<Customer> findByLoyaltyTier(@Param("loyaltyTier") com.example.food_delivery.domain.enums.LoyaltyTier loyaltyTier);
}