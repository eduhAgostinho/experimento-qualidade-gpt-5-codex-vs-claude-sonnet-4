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
     * Finds kitchen jobs by status
     * @param status The kitchen job status
     * @return List of kitchen jobs with the specified status
     */
    List<KitchenJob> findByStatus(KitchenJobStatus status);

    /**
     * Finds kitchen job by order ID
     * @param orderId The order ID
     * @return Optional containing the kitchen job if found
     */
    Optional<KitchenJob> findByOrderId(Long orderId);

    /**
     * Finds kitchen jobs ordered by creation time
     * @return List of kitchen jobs ordered by creation time
     */
    @Query("SELECT kj FROM KitchenJob kj ORDER BY kj.createdAt ASC")
    List<KitchenJob> findAllOrderedByCreatedAt();

    /**
     * Finds kitchen jobs by status ordered by creation time
     * @param status The kitchen job status
     * @return List of kitchen jobs with the specified status ordered by creation time
     */
    List<KitchenJob> findByStatusOrderByCreatedAtAsc(KitchenJobStatus status);

    /**
     * Counts kitchen jobs by status
     * @param status The kitchen job status
     * @return Number of kitchen jobs with the specified status
     */
    long countByStatus(KitchenJobStatus status);
}