package com.example.food_delivery.controller;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.service.KitchenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Kitchen operations
 */
@RestController
@RequestMapping("/api/v1/kitchen")
@RequiredArgsConstructor
@Slf4j
public class KitchenController {

    private final KitchenService kitchenService;

    /**
     * Retrieves all kitchen jobs
     * @return ResponseEntity with List of KitchenJobResponse
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<KitchenJobResponse>> getAllKitchenJobs() {
        log.info("REST request to get all kitchen jobs");
        
        List<KitchenJobResponse> response = kitchenService.findAllKitchenJobs();
        return ResponseEntity.ok(response);
    }

    /**
     * Starts preparation of a kitchen job
     * @param id The kitchen job ID
     * @return ResponseEntity with updated KitchenJobResponse
     */
    @PutMapping("/jobs/{id}/start")
    public ResponseEntity<KitchenJobResponse> startKitchenJob(@PathVariable Long id) {
        log.info("REST request to start kitchen job ID: {}", id);
        
        KitchenJobResponse response = kitchenService.startKitchenJob(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Finishes preparation of a kitchen job
     * @param id The kitchen job ID
     * @return ResponseEntity with updated KitchenJobResponse
     */
    @PutMapping("/jobs/{id}/finish")
    public ResponseEntity<KitchenJobResponse> finishKitchenJob(@PathVariable Long id) {
        log.info("REST request to finish kitchen job ID: {}", id);
        
        KitchenJobResponse response = kitchenService.finishKitchenJob(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves kitchen statistics
     * @return ResponseEntity with kitchen statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<KitchenService.KitchenStatistics> getKitchenStatistics() {
        log.info("REST request to get kitchen statistics");
        
        KitchenService.KitchenStatistics response = kitchenService.getKitchenStatistics();
        return ResponseEntity.ok(response);
    }
}