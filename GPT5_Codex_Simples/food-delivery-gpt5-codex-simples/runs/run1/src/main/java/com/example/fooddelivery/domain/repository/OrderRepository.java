package com.example.fooddelivery.domain.repository;

import com.example.fooddelivery.domain.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
