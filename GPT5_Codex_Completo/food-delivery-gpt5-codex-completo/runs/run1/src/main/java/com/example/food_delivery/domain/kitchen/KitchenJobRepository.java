package com.example.food_delivery.domain.kitchen;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KitchenJobRepository extends JpaRepository<KitchenJob, UUID> {

    List<KitchenJob> findAllByStatusOrderByCreatedAtAsc(KitchenJobStatus status);

    Optional<KitchenJob> findByOrderId(UUID orderId);
}
