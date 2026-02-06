package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {

    List<KitchenJob> findAllByStatusOrderByCreatedAtAsc(KitchenStatus status);

    Optional<KitchenJob> findByOrderId(Long orderId);
}
