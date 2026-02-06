package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.api.mapper.KitchenJobMapper;
import com.example.food_delivery.service.KitchenJobService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kitchen/jobs")
public class KitchenJobController {

    private final KitchenJobService kitchenJobService;
    private final KitchenJobMapper kitchenJobMapper;

    public KitchenJobController(KitchenJobService kitchenJobService, KitchenJobMapper kitchenJobMapper) {
        this.kitchenJobService = kitchenJobService;
        this.kitchenJobMapper = kitchenJobMapper;
    }

    @GetMapping
    public List<KitchenJobResponse> listJobs() {
        return kitchenJobService.findAll().stream()
                .map(kitchenJobMapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}/start")
    public KitchenJobResponse startJob(@PathVariable Long id) {
        return kitchenJobMapper.toResponse(kitchenJobService.startJob(id));
    }

    @PutMapping("/{id}/finish")
    public KitchenJobResponse finishJob(@PathVariable Long id) {
        return kitchenJobMapper.toResponse(kitchenJobService.finishJob(id));
    }
}
