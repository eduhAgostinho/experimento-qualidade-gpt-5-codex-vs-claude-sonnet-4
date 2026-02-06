package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.response.KitchenJobResponse;
import com.example.food_delivery.api.mapper.KitchenJobMapper;
import com.example.food_delivery.domain.service.KitchenService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/kitchen/jobs")
@Validated
public class KitchenController {

    private final KitchenService kitchenService;
    private final KitchenJobMapper kitchenJobMapper;

    public KitchenController(KitchenService kitchenService, KitchenJobMapper kitchenJobMapper) {
        this.kitchenService = kitchenService;
        this.kitchenJobMapper = kitchenJobMapper;
    }

    @GetMapping
    public ResponseEntity<List<KitchenJobResponse>> list() {
        var jobs = kitchenJobMapper.toResponseList(kitchenService.listJobs());
        return ResponseEntity.ok(jobs);
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<KitchenJobResponse> start(@PathVariable Long id) {
        var job = kitchenService.startJob(id);
        return ResponseEntity.ok(kitchenJobMapper.toResponse(job));
    }

    @PutMapping("/{id}/finish")
    public ResponseEntity<KitchenJobResponse> finish(@PathVariable Long id) {
        var job = kitchenService.finishJob(id);
        return ResponseEntity.ok(kitchenJobMapper.toResponse(job));
    }
}
