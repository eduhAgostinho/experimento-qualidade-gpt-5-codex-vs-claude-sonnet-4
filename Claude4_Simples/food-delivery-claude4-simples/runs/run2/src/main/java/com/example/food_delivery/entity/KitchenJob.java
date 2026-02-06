package com.example.food_delivery.entity;

import com.example.food_delivery.enums.KitchenJobStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "kitchen_jobs")
public class KitchenJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime finishedAt;
    
    @Column(length = 500)
    private String notes;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void startPreparation() {
        if (status != KitchenJobStatus.NA_FILA) {
            throw new IllegalStateException("Apenas tarefas na fila podem ser iniciadas");
        }
        status = KitchenJobStatus.EM_PREPARO;
        startedAt = LocalDateTime.now();
    }
    
    public void finish() {
        if (status != KitchenJobStatus.EM_PREPARO) {
            throw new IllegalStateException("Apenas tarefas em preparo podem ser finalizadas");
        }
        status = KitchenJobStatus.PRONTO;
        finishedAt = LocalDateTime.now();
    }
    
    public boolean isReady() {
        return status == KitchenJobStatus.PRONTO;
    }
}