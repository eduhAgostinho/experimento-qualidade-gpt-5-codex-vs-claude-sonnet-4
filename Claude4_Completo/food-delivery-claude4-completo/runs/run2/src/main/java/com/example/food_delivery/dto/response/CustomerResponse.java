package com.example.food_delivery.dto.response;

import com.example.food_delivery.domain.enums.LoyaltyTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for customer response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LoyaltyTier loyaltyTier;
    private BigDecimal loyaltyPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}