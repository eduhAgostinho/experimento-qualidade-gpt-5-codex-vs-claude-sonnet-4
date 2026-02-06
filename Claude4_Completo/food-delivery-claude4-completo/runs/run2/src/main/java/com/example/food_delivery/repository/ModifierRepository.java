package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.Modifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Modifier entity
 */
@Repository
public interface ModifierRepository extends JpaRepository<Modifier, Long> {

    /**
     * Finds available modifiers
     * @return List of available modifiers
     */
    List<Modifier> findByAvailableTrue();

    /**
     * Finds modifiers by their IDs that are available
     * @param ids List of modifier IDs
     * @return List of available modifiers with the specified IDs
     */
    List<Modifier> findByIdInAndAvailableTrue(List<Long> ids);
}