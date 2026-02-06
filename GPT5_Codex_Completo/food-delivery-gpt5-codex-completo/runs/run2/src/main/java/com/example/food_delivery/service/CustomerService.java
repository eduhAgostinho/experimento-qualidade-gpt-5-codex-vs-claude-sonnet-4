package com.example.food_delivery.service;

import com.example.food_delivery.domain.model.Customer;

import java.util.List;

public interface CustomerService {

    Customer createCustomer(Customer customer);

    Customer findById(Long id);

    List<Customer> findAll();
}
