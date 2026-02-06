package com.example.food_delivery.entity;

import com.example.food_delivery.enums.KitchenJobStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "kitchen_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KitchenJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private KitchenJobStatus status = KitchenJobStatus.NA_FILA;
    
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column
    private LocalDateTime startedAt;
    
    @Column
    private LocalDateTime completedAt;
    
    public boolean canStart() {
        return status == KitchenJobStatus.NA_FILA;
    }
    
    public boolean canFinish() {
        return status == KitchenJobStatus.EM_PREPARO;
    }
    
    public void start() {
        if (canStart()) {
            this.status = KitchenJobStatus.EM_PREPARO;
            this.startedAt = LocalDateTime.now();
        }
    }
    
    public void finish() {
        if (canFinish()) {
            this.status = KitchenJobStatus.PRONTO;
            this.completedAt = LocalDateTime.now();
        }
    }
}