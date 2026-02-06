package com.example.food_delivery.dto.response;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de resposta para cliente
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private LoyaltyTier loyaltyTier;
    private BigDecimal loyaltyPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}