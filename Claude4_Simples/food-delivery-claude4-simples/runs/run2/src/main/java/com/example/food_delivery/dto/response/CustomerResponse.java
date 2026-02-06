package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.CustomerType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CustomerResponse {
    
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private CustomerType customerType;
    private BigDecimal loyaltyPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}