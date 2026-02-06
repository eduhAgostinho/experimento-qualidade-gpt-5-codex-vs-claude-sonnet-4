package com.example.food_delivery.controller;

import com.example.food_delivery.dto.response.KitchenJobResponse;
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
    public ResponseEntity<List<KitchenJobResponse>> getAllJobs() {
        List<KitchenJobResponse> jobs = kitchenService.getAllJobs();
        return ResponseEntity.ok(jobs);
    }
    
    @PutMapping("/jobs/{id}/start")
    public ResponseEntity<KitchenJobResponse> startJob(@PathVariable Long id) {
        KitchenJobResponse response = kitchenService.startJob(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/jobs/{id}/finish")
    public ResponseEntity<KitchenJobResponse> finishJob(@PathVariable Long id) {
        KitchenJobResponse response = kitchenService.finishJob(id);
        return ResponseEntity.ok(response);
    }
}