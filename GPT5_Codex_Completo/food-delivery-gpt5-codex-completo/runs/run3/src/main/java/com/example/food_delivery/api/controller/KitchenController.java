package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.api.mapper.KitchenJobMapper;
import com.example.food_delivery.service.KitchenService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/kitchen/jobs")
public class KitchenController {

    private final KitchenService kitchenService;
    private final KitchenJobMapper kitchenJobMapper;

    public KitchenController(KitchenService kitchenService, KitchenJobMapper kitchenJobMapper) {
        this.kitchenService = kitchenService;
        this.kitchenJobMapper = kitchenJobMapper;
    }

    @GetMapping
    public List<KitchenJobResponse> listJobs() {
        return kitchenService.listJobs().stream()
                .map(kitchenJobMapper::toResponse)
                .toList();
    }

    @PutMapping("/{id}/start")
    public KitchenJobResponse start(@PathVariable Long id) {
        return kitchenJobMapper.toResponse(kitchenService.startJob(id));
    }

    @PutMapping("/{id}/finish")
    public KitchenJobResponse finish(@PathVariable Long id) {
        return kitchenJobMapper.toResponse(kitchenService.finishJob(id));
    }
}
