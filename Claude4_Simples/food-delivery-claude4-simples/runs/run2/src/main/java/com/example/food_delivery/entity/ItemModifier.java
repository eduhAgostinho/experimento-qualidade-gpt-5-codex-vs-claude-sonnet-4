package com.example.food_delivery.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "item_modifiers")
public class ItemModifier {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 200)
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceChange = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private Boolean available = true;
}