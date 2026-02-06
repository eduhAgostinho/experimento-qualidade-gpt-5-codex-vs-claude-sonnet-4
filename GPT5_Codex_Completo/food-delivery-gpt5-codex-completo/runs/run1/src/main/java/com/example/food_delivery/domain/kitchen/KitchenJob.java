package com.example.food_delivery.domain.kitchen;

import com.example.food_delivery.domain.order.CustomerOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "kitchen_jobs")
public class KitchenJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private CustomerOrder order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    private OffsetDateTime startedAt;

    private OffsetDateTime finishedAt;

    protected KitchenJob() {
        // JPA only
    }

    public KitchenJob(CustomerOrder order) {
        this.order = order;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public void assignOrder(CustomerOrder order) {
        this.order = order;
    }

    public KitchenJobStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }

    public void start() {
        if (!status.canTransitionTo(KitchenJobStatus.EM_PREPARO)) {
            throw new IllegalStateException("Job cannot be started from status " + status);
        }
        this.status = KitchenJobStatus.EM_PREPARO;
        this.startedAt = OffsetDateTime.now();
    }

    public void finish() {
        if (!status.canTransitionTo(KitchenJobStatus.PRONTO)) {
            throw new IllegalStateException("Job cannot be finished from status " + status);
        }
        this.status = KitchenJobStatus.PRONTO;
        this.finishedAt = OffsetDateTime.now();
    }
}
