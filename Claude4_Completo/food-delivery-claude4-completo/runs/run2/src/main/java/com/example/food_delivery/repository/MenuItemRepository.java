package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for MenuItem entity
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    /**
     * Finds menu items by category
     * @param category The category name
     * @return List of menu items in the specified category
     */
    List<MenuItem> findByCategory(String category);

    /**
     * Finds available menu items
     * @return List of available menu items
     */
    List<MenuItem> findByAvailableTrue();

    /**
     * Finds available menu items by category
     * @param category The category name
     * @return List of available menu items in the specified category
     */
    List<MenuItem> findByCategoryAndAvailableTrue(String category);

    /**
     * Finds menu items by name containing the search term (case insensitive)
     * @param name The search term
     * @return List of menu items matching the search
     */
    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<MenuItem> findByNameContainingIgnoreCase(@Param("name") String name);
}