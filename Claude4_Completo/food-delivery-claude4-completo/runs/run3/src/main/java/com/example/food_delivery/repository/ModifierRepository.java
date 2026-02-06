package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.Modifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para entidade Modifier
 */
@Repository
public interface ModifierRepository extends JpaRepository<Modifier, Long> {

    /**
     * Busca modificadores por item do menu
     */
    List<Modifier> findByMenuItemId(Long menuItemId);

    /**
     * Busca modificadores disponíveis por item do menu
     */
    List<Modifier> findByMenuItemIdAndAvailableTrue(Long menuItemId);

    /**
     * Busca modificadores disponíveis
     */
    List<Modifier> findByAvailableTrue();
}