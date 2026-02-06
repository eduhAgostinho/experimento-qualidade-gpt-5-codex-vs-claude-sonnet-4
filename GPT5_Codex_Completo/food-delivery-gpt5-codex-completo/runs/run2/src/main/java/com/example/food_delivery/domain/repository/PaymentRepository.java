package com.example.food_delivery.domain.repository;

import com.example.food_delivery.domain.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
