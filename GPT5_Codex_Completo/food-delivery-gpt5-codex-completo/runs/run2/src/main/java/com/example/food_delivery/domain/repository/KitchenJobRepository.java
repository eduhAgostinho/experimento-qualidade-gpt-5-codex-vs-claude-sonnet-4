package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.model.KitchenJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {
    List<KitchenJob> findByStatus(KitchenJobStatus status);
}
