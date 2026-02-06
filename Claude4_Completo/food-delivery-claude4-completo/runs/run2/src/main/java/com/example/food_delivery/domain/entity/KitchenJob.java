package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * KitchenJob entity representing a kitchen task for order preparation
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
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @NotNull(message = "Order is mandatory")
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Starts the kitchen job preparation
     * @return true if job was successfully started
     */
    public boolean startPreparation() {
        if (status == KitchenJobStatus.NA_FILA) {
            this.status = KitchenJobStatus.EM_PREPARO;
            this.startedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }

    /**
     * Finishes the kitchen job preparation
     * @return true if job was successfully finished
     */
    public boolean finishPreparation() {
        if (status == KitchenJobStatus.EM_PREPARO) {
            this.status = KitchenJobStatus.PRONTO;
            this.finishedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }

    /**
     * Checks if job can be started
     * @return true if job is in queue
     */
    public boolean canBeStarted() {
        return status == KitchenJobStatus.NA_FILA;
    }

    /**
     * Checks if job can be finished
     * @return true if job is in preparation
     */
    public boolean canBeFinished() {
        return status == KitchenJobStatus.EM_PREPARO;
    }

    /**
     * Checks if job is ready
     * @return true if job is ready
     */
    public boolean isReady() {
        return status == KitchenJobStatus.PRONTO;
    }

    /**
     * Calculates preparation time in minutes
     * @return preparation time in minutes, or null if not finished
     */
    public Long getPreparationTimeInMinutes() {
        if (startedAt != null && finishedAt != null) {
            return java.time.Duration.between(startedAt, finishedAt).toMinutes();
        }
        return null;
    }
}