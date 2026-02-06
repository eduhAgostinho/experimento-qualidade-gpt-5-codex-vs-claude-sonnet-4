package com.example.food_delivery.service;

import com.example.food_delivery.domain.model.KitchenJob;

import java.util.List;

public interface KitchenJobService {

    List<KitchenJob> findAll();

    KitchenJob startJob(Long jobId);

    KitchenJob finishJob(Long jobId);
}
