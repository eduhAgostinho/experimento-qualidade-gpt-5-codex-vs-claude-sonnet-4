package com.example.fooddelivery.domain.repository;

import com.example.fooddelivery.domain.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
