package com.example.food_delivery.repository;

import com.example.food_delivery.entity.KitchenJob;
import com.example.food_delivery.enums.KitchenJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {
    
    List<KitchenJob> findByStatus(KitchenJobStatus status);
    
    Optional<KitchenJob> findByOrderId(Long orderId);
    
    @Query("SELECT kj FROM KitchenJob kj ORDER BY kj.createdAt ASC")
    List<KitchenJob> findAllOrderByCreatedAtAsc();
    
    @Query("SELECT kj FROM KitchenJob kj WHERE kj.status = 'NA_FILA' ORDER BY kj.createdAt ASC")
    List<KitchenJob> findQueuedJobsOrderByCreatedAt();
}