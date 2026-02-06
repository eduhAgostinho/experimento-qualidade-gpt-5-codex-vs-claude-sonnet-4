package com.example.fooddelivery.domain.repository;

import com.example.fooddelivery.domain.model.KitchenJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {
}
