package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.model.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {
            "customer",
            "items",
            "items.modifiers",
            "kitchenJob"
    })
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {
        "customer",
        "items",
        "items.modifiers",
        "kitchenJob"
    })
    List<Order> findAll();
}
