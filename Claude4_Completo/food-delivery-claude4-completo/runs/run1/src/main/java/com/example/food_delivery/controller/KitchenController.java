package com.example.food_delivery.controller;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.service.KitchenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Kitchen operations
 */
@RestController
@RequestMapping("/api/v1/kitchen")
@RequiredArgsConstructor
@Slf4j
public class KitchenController {

    private final KitchenService kitchenService;

    /**
     * Retrieves all kitchen jobs
     * @return list of kitchen job responses
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<KitchenJobResponse>> getAllKitchenJobs() {
        log.info("GET /api/v1/kitchen/jobs - Retrieving all kitchen jobs");
        
        List<KitchenJobResponse> jobs = kitchenService.getAllKitchenJobs();
        
        return ResponseEntity.ok(jobs);
    }

    /**
     * Starts preparation of a kitchen job
     * @param id kitchen job ID
     * @return updated kitchen job response
     */
    @PutMapping("/jobs/{id}/start")
    public ResponseEntity<KitchenJobResponse> startKitchenJob(@PathVariable Long id) {
        log.info("PUT /api/v1/kitchen/jobs/{}/start - Starting kitchen job", id);
        
        KitchenJobResponse job = kitchenService.startKitchenJob(id);
        
        return ResponseEntity.ok(job);
    }

    /**
     * Finishes preparation of a kitchen job
     * @param id kitchen job ID
     * @return updated kitchen job response
     */
    @PutMapping("/jobs/{id}/finish")
    public ResponseEntity<KitchenJobResponse> finishKitchenJob(@PathVariable Long id) {
        log.info("PUT /api/v1/kitchen/jobs/{}/finish - Finishing kitchen job", id);
        
        KitchenJobResponse job = kitchenService.finishKitchenJob(id);
        
        return ResponseEntity.ok(job);
    }
}