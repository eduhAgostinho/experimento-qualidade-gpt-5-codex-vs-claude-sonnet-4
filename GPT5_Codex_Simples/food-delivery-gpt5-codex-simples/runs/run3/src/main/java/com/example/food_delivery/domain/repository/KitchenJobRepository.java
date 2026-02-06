package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.model.KitchenJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {
}
