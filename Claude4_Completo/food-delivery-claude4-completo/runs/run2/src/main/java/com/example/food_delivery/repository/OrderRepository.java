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
     * Finds orders by customer ID
     * @param customerId The customer ID
     * @return List of orders for the specified customer
     */
    List<Order> findByCustomerId(Long customerId);

    /**
     * Finds orders by status
     * @param status The order status
     * @return List of orders with the specified status
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Finds orders created between two dates
     * @param startDate Start date
     * @param endDate End date
     * @return List of orders created within the date range
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);

    /**
     * Finds orders by customer ID and status
     * @param customerId The customer ID
     * @param status The order status
     * @return List of orders for the customer with the specified status
     */
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);

    /**
     * Finds orders that can be dispatched (status = CRIADO and kitchen job is ready)
     * @return List of orders ready for dispatch
     */
    @Query("SELECT o FROM Order o JOIN o.kitchenJob kj WHERE o.status = 'CRIADO' AND kj.status = 'PRONTO'")
    List<Order> findOrdersReadyForDispatch();
}