package com.example.food_delivery.domain.order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, UUID> {

    @EntityGraph(attributePaths = {"customer", "items", "items.modifiers", "kitchenJob"})
    Optional<CustomerOrder> findDetailedById(UUID id);

    @EntityGraph(attributePaths = {"customer"})
    List<CustomerOrder> findAllByCustomerId(UUID customerId);
}
