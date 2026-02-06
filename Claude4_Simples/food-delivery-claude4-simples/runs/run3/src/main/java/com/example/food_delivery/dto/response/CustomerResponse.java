package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.LoyaltyLevel;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LoyaltyLevel loyaltyLevel;
    private Integer loyaltyPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}