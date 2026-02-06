package com.example.fooddelivery.api.dto.request;

import com.example.fooddelivery.domain.model.enumtype.LoyaltyTier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerCreateRequest(
        @NotBlank(message = "Nome é obrigatório") String name,
        @NotBlank(message = "Email é obrigatório") @Email(message = "Email inválido") String email,
        LoyaltyTier loyaltyTier
) {
}
