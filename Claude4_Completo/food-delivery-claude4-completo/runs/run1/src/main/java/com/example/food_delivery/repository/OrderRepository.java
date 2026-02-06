package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.Order;
import com.example.food_delivery.domain.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Order entity
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find orders by customer ID
     * @param customerId customer ID
     * @return list of orders
     */
    List<Order> findByCustomerId(Long customerId);

    /**
     * Find orders by status
     * @param status order status
     * @return list of orders
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Find orders created within date range
     * @param startDate start date
     * @param endDate end date
     * @return list of orders
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * Find orders by customer and status
     * @param customerId customer ID
     * @param status order status
     * @return list of orders
     */
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);
}