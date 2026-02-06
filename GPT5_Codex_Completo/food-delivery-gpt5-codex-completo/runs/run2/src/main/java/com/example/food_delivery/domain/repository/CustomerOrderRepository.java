package com.example.food_delivery.domain.repository;package com.example.food_delivery.domain.repository;



import com.example.food_delivery.domain.enums.OrderStatus;import com.example.food_delivery.domain.enums.OrderStatus;

import com.example.food_delivery.domain.model.CustomerOrder;import com.example.food_delivery.domain.model.CustomerOrder;

import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.JpaRepository;



import java.util.List;import java.util.List;



public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findByStatus(OrderStatus status);    List<CustomerOrder> findByStatus(OrderStatus status);

}}

