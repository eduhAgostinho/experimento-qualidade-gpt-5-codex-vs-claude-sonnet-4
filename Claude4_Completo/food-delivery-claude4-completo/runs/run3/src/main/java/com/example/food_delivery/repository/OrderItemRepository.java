package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para entidade OrderItem
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Busca itens por pedido
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * Busca itens por item do menu
     */
    List<OrderItem> findByMenuItemId(Long menuItemId);
}