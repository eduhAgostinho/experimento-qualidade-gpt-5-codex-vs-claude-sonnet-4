package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for OrderItem entity
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Finds order items by order ID
     * @param orderId The order ID
     * @return List of order items for the specified order
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * Finds order items by menu item ID
     * @param menuItemId The menu item ID
     * @return List of order items for the specified menu item
     */
    List<OrderItem> findByMenuItemId(Long menuItemId);

    /**
     * Calculates total quantity of a menu item across all orders
     * @param menuItemId The menu item ID
     * @return Total quantity ordered
     */
    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.menuItem.id = :menuItemId")
    Long getTotalQuantityByMenuItemId(@Param("menuItemId") Long menuItemId);
}