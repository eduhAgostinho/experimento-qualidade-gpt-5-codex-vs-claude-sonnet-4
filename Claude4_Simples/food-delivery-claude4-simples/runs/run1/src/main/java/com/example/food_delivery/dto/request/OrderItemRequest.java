package com.example.food_delivery.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderItemRequest {
    
    @NotBlank(message = "Nome do item é obrigatório")
    private String itemName;
    
    @NotNull(message = "Preço base é obrigatório")
    @Positive(message = "Preço base deve ser positivo")
    private BigDecimal basePrice;
    
    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    private Integer quantity = 1;
    
    @Valid
    private List<ItemModifierRequest> modifiers;
}