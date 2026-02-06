package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Entidade representando uma tarefa da cozinha
 */
@Entity
@Table(name = "kitchen_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class KitchenJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;

    @Column(name = "estimated_preparation_time")
    private Integer estimatedPreparationTimeMinutes;

    @Column(name = "priority_level")
    @Builder.Default
    private Integer priorityLevel = 1;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Inicia o preparo da tarefa
     */
    public void startPreparation() {
        if (status != KitchenJobStatus.NA_FILA) {
            throw new IllegalStateException("Tarefa só pode ser iniciada se estiver NA_FILA");
        }
        
        this.status = KitchenJobStatus.EM_PREPARO;
        this.startedAt = LocalDateTime.now();
    }

    /**
     * Finaliza o preparo da tarefa
     */
    public void finishPreparation() {
        if (status != KitchenJobStatus.EM_PREPARO) {
            throw new IllegalStateException("Tarefa só pode ser finalizada se estiver EM_PREPARO");
        }
        
        this.status = KitchenJobStatus.PRONTO;
        this.finishedAt = LocalDateTime.now();
    }

    /**
     * Calcula o tempo estimado de preparo baseado nos itens do pedido
     */
    public void calculateEstimatedPreparationTime() {
        if (order != null && order.getItems() != null) {
            Integer totalTime = order.getItems().stream()
                    .filter(item -> item.getMenuItem() != null)
                    .mapToInt(item -> {
                        Integer prepTime = item.getMenuItem().getPreparationTimeMinutes();
                        return (prepTime != null ? prepTime : 15) * item.getQuantity();
                    })
                    .sum();
            
            this.estimatedPreparationTimeMinutes = Math.max(totalTime, 5); // Mínimo 5 minutos
        }
    }

    /**
     * Define prioridade baseada no tipo de entrega
     */
    public void setPriorityBasedOnDeliveryType() {
        if (order != null && order.getDeliveryType() != null) {
            switch (order.getDeliveryType()) {
                case EXPRESS:
                    this.priorityLevel = 3; // Alta prioridade
                    break;
                case NORMAL:
                default:
                    this.priorityLevel = 1; // Prioridade normal
                    break;
            }
        }
    }
}