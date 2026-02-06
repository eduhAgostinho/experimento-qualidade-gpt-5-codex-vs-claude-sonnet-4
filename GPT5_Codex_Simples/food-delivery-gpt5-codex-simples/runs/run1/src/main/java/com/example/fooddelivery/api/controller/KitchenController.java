package com.example.fooddelivery.api.controller;

import com.example.fooddelivery.api.dto.response.KitchenJobResponse;
import com.example.fooddelivery.domain.service.KitchenService;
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

    public KitchenController(KitchenService kitchenService) {
        this.kitchenService = kitchenService;
    }

    @GetMapping
    public List<KitchenJobResponse> listJobs() {
        return kitchenService.listJobs();
    }

    @PutMapping("/{id}/start")
    public KitchenJobResponse start(@PathVariable Long id) {
        return kitchenService.start(id);
    }

    @PutMapping("/{id}/finish")
    public KitchenJobResponse finish(@PathVariable Long id) {
        return kitchenService.finish(id);
    }
}
