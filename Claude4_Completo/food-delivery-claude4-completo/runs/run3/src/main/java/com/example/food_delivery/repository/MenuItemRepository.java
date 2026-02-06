package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para entidade MenuItem
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    /**
     * Busca itens disponíveis
     */
    List<MenuItem> findByAvailableTrue();

    /**
     * Busca itens por categoria
     */
    List<MenuItem> findByCategory(String category);

    /**
     * Busca itens disponíveis por categoria
     */
    List<MenuItem> findByCategoryAndAvailableTrue(String category);

    /**
     * Busca itens por nome contendo texto (case insensitive)
     */
    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<MenuItem> findByNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Busca categorias distintas
     */
    @Query("SELECT DISTINCT m.category FROM MenuItem m WHERE m.category IS NOT NULL ORDER BY m.category")
    List<String> findDistinctCategories();
}