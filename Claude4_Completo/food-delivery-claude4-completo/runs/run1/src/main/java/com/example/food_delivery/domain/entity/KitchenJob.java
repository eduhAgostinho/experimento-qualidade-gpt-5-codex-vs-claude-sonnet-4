package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Kitchen job entity representing cooking tasks for orders
 */
@Entity
@Table(name = "kitchen_jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime finishedAt;

    @Column(length = 500)
    private String notes;

    /**
     * Starts the preparation of this kitchen job
     */
    public void startPreparation() {
        if (this.status != KitchenJobStatus.NA_FILA) {
            throw new IllegalStateException("Only jobs in queue can be started");
        }
        this.status = KitchenJobStatus.EM_PREPARO;
        this.startedAt = LocalDateTime.now();
    }

    /**
     * Finishes the preparation of this kitchen job
     */
    public void finishPreparation() {
        if (this.status != KitchenJobStatus.EM_PREPARO) {
            throw new IllegalStateException("Only jobs in preparation can be finished");
        }
        this.status = KitchenJobStatus.PRONTO;
        this.finishedAt = LocalDateTime.now();
    }

    /**
     * Checks if the kitchen job is ready
     * @return true if status is PRONTO
     */
    public boolean isReady() {
        return this.status == KitchenJobStatus.PRONTO;
    }

    /**
     * Gets the estimated preparation time in minutes
     * @return estimated time in minutes
     */
    public int getEstimatedPreparationTime() {
        if (order == null || order.getItems().isEmpty()) {
            return 15; // default time
        }
        // Simple calculation: 5 minutes per item + 10 base minutes
        return Math.max(15, order.getItems().size() * 5 + 10);
    }
}