package com.example.food_delivery.dto.response;

import com.example.food_delivery.enums.CustomerTier;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private CustomerTier tier;
    private Integer loyaltyPoints;
    private LocalDateTime createdAt;
}