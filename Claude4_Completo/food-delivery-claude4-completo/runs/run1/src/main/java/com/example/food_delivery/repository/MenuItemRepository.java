package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for MenuItem entity
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    /**
     * Find all available menu items
     * @return list of available menu items
     */
    List<MenuItem> findByAvailableTrue();

    /**
     * Find menu items by category
     * @param category menu item category
     * @return list of menu items
     */
    List<MenuItem> findByCategory(String category);

    /**
     * Find menu items by name containing (case insensitive)
     * @param name name to search
     * @return list of menu items
     */
    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<MenuItem> findByNameContainingIgnoreCase(String name);
}