package com.example.food_delivery.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "kitchen_jobs")
public class KitchenJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private RestaurantOrder order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    private OffsetDateTime startedAt;

    private OffsetDateTime finishedAt;

    protected KitchenJob() {
    }

    public KitchenJob(RestaurantOrder order) {
        this.order = order;
    }

    public Long getId() {
        return id;
    }

    public RestaurantOrder getOrder() {
        return order;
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
        this.status = KitchenJobStatus.EM_PREPARO;
        this.startedAt = OffsetDateTime.now();
    }

    public void finish() {
        this.status = KitchenJobStatus.PRONTO;
        this.finishedAt = OffsetDateTime.now();
    }
}
