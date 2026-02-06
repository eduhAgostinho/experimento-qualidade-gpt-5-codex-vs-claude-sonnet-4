package com.example.food_delivery.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class OrderItemRequest {
    
    @NotNull(message = "ID do item do menu é obrigatório")
    private Long menuItemId;
    
    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    private Integer quantity;
    
    private List<Long> modifierIds;
    
    @Size(max = 500, message = "Instruções especiais não podem exceder 500 caracteres")
    private String specialInstructions;
}