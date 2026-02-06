package com.example.food_delivery.controller;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.enums.KitchenJobStatus;
import com.example.food_delivery.service.KitchenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kitchen")
@RequiredArgsConstructor
public class KitchenController {
    
    private final KitchenService kitchenService;
    
    @GetMapping("/jobs")
    public ResponseEntity<List<KitchenJobResponse>> getAllKitchenJobs(
            @RequestParam(required = false) KitchenJobStatus status) {
        List<KitchenJobResponse> response = status != null 
                ? kitchenService.getKitchenJobsByStatus(status)
                : kitchenService.getAllKitchenJobs();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/jobs/{id}/start")
    public ResponseEntity<KitchenJobResponse> startKitchenJob(@PathVariable Long id) {
        KitchenJobResponse response = kitchenService.startKitchenJob(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/jobs/{id}/finish")
    public ResponseEntity<KitchenJobResponse> finishKitchenJob(@PathVariable Long id) {
        KitchenJobResponse response = kitchenService.finishKitchenJob(id);
        return ResponseEntity.ok(response);
    }
}