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
 * Repository para entidade Order
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Busca pedidos por cliente
     */
    List<Order> findByCustomerId(Long customerId);

    /**
     * Busca pedidos por status
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Busca pedidos por cliente e status
     */
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);

    /**
     * Busca pedidos criados em um período
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * Busca pedidos entregues por cliente
     */
    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId AND o.status = 'ENTREGUE' ORDER BY o.deliveredAt DESC")
    List<Order> findDeliveredOrdersByCustomer(@Param("customerId") Long customerId);

    /**
     * Conta pedidos por status
     */
    long countByStatus(OrderStatus status);
}