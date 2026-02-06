package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.model.OrderStatus;
import com.example.food_delivery.domain.model.RestaurantOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantOrderRepository extends JpaRepository<RestaurantOrder, Long> {

    List<RestaurantOrder> findByStatus(OrderStatus status);
}
