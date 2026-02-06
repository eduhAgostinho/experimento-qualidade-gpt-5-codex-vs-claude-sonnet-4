package com.example.food_delivery.api.controller;

import com.example.food_delivery.api.dto.KitchenJobListResponse;
import com.example.food_delivery.api.dto.KitchenJobResponse;
import com.example.food_delivery.api.mapper.OrderMapper;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.service.KitchenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kitchen/jobs")
public class KitchenController {

    private final KitchenService kitchenService;

    public KitchenController(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }

    @GetMapping
    public KitchenJobListResponse listJobs() {
        List<KitchenJob> jobs = kitchenService.listJobs();
        List<KitchenJobResponse> jobResponses = jobs.stream()
                .map(job -> new KitchenJobResponse(
                        job.getId(),
                        job.getStatus(),
                        job.getCreatedAt(),
                        job.getStartedAt(),
                        job.getFinishedAt()
                ))
                .toList();
        return new KitchenJobListResponse(jobResponses);
    }

    @PutMapping("/{id}/start")
    public KitchenJobResponse startJob(@PathVariable Long id) {
        KitchenJob job = kitchenService.startJob(id);
        return new KitchenJobResponse(job.getId(), job.getStatus(), job.getCreatedAt(), job.getStartedAt(), job.getFinishedAt());
    }

    @PutMapping("/{id}/finish")
    public KitchenJobResponse finishJob(@PathVariable Long id) {
        KitchenJob job = kitchenService.finishJob(id);
        return new KitchenJobResponse(job.getId(), job.getStatus(), job.getCreatedAt(), job.getStartedAt(), job.getFinishedAt());
    }
}
