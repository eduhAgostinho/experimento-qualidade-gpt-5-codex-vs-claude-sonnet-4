package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.kitchen.KitchenJobResponse;
import com.example.food_delivery.api.mapper.KitchenMapper;
import com.example.food_delivery.service.kitchen.KitchenService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/kitchen/jobs")
public class KitchenController {

    private final KitchenService kitchenService;
    private final KitchenMapper kitchenMapper;

    public KitchenController(KitchenService kitchenService, KitchenMapper kitchenMapper) {
        this.kitchenService = kitchenService;
        this.kitchenMapper = kitchenMapper;
    }

    @GetMapping
    public List<KitchenJobResponse> listJobs() {
        return kitchenMapper.toResponse(kitchenService.listJobs());
    }

    @PutMapping("/{id}/start")
    public KitchenJobResponse startJob(@PathVariable UUID id) {
        return kitchenMapper.toResponse(kitchenService.startJob(id));
    }

    @PutMapping("/{id}/finish")
    public KitchenJobResponse finishJob(@PathVariable UUID id) {
        return kitchenMapper.toResponse(kitchenService.finishJob(id));
    }
}
