package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.KitchenJob;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for KitchenJob entity
 */
@Repository
public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {

    /**
     * Find kitchen job by order ID
     * @param orderId order ID
     * @return optional kitchen job
     */
    Optional<KitchenJob> findByOrderId(Long orderId);

    /**
     * Find kitchen jobs by status
     * @param status kitchen job status
     * @return list of kitchen jobs
     */
    List<KitchenJob> findByStatus(KitchenJobStatus status);

    /**
     * Find kitchen jobs ordered by created date (oldest first)
     * @return list of kitchen jobs
     */
    @Query("SELECT k FROM KitchenJob k ORDER BY k.createdAt ASC")
    List<KitchenJob> findAllOrderByCreatedAtAsc();

    /**
     * Find kitchen jobs by status ordered by created date
     * @param status kitchen job status
     * @return list of kitchen jobs
     */
    List<KitchenJob> findByStatusOrderByCreatedAtAsc(KitchenJobStatus status);
}