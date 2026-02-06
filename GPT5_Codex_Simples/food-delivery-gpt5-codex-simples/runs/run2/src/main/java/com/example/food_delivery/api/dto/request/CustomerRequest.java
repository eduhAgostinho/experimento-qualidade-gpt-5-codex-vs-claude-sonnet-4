package com.example.food_delivery.api.dto.request;

import com.example.food_delivery.domain.model.LoyaltyTier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank(message = "Nome é obrigatório") String name,
        @NotBlank(message = "E-mail é obrigatório") @Email(message = "E-mail inválido") String email,
        LoyaltyTier loyaltyTier
) {
}
