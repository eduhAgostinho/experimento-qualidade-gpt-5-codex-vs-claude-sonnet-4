package com.example.food_delivery.repository;

import com.example.food_delivery.entity.ItemModifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemModifierRepository extends JpaRepository<ItemModifier, Long> {
    
    List<ItemModifier> findByOrderItemId(Long orderItemId);
}