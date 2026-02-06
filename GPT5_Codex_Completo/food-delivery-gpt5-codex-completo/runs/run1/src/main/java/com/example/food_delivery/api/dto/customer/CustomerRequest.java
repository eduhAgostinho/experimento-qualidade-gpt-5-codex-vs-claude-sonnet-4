package com.example.food_delivery.api.dto.customer;

import com.example.food_delivery.domain.customer.LoyaltyTier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email")
    String email,

    @NotBlank(message = "Phone is required")
    String phone,

    LoyaltyTier loyaltyTier
) {
    public LoyaltyTier loyaltyTierOrDefault() {
        return loyaltyTier == null ? LoyaltyTier.STANDARD : loyaltyTier;
    }
}
