package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
}
