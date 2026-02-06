package com.example.food_delivery.controller;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.service.KitchenJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para gerenciamento de tarefas da cozinha
 */
@RestController
@RequestMapping("/api/v1/kitchen")
@RequiredArgsConstructor
@Slf4j
public class KitchenController {

    private final KitchenJobService kitchenJobService;

    /**
     * Lista todas as tarefas da cozinha
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<KitchenJobResponse>> getAllJobs() {
        log.info("Recebida requisição para listar todas as tarefas da cozinha");
        
        List<KitchenJobResponse> response = kitchenJobService.findAllJobs();
        return ResponseEntity.ok(response);
    }

    /**
     * Lista tarefas na fila
     */
    @GetMapping("/jobs/queue")
    public ResponseEntity<List<KitchenJobResponse>> getQueuedJobs() {
        log.info("Recebida requisição para listar tarefas na fila");
        
        List<KitchenJobResponse> response = kitchenJobService.findQueuedJobs();
        return ResponseEntity.ok(response);
    }

    /**
     * Lista tarefas em preparo
     */
    @GetMapping("/jobs/in-preparation")
    public ResponseEntity<List<KitchenJobResponse>> getJobsInPreparation() {
        log.info("Recebida requisição para listar tarefas em preparo");
        
        List<KitchenJobResponse> response = kitchenJobService.findJobsInPreparation();
        return ResponseEntity.ok(response);
    }

    /**
     * Inicia preparo de uma tarefa
     */
    @PutMapping("/jobs/{id}/start")
    public ResponseEntity<KitchenJobResponse> startJob(@PathVariable Long id) {
        log.info("Recebida requisição para iniciar preparo da tarefa ID: {}", id);
        
        KitchenJobResponse response = kitchenJobService.startJob(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Finaliza preparo de uma tarefa
     */
    @PutMapping("/jobs/{id}/finish")
    public ResponseEntity<KitchenJobResponse> finishJob(@PathVariable Long id) {
        log.info("Recebida requisição para finalizar preparo da tarefa ID: {}", id);
        
        KitchenJobResponse response = kitchenJobService.finishJob(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca tarefa por ID
     */
    @GetMapping("/jobs/{id}")
    public ResponseEntity<KitchenJobResponse> getJob(@PathVariable Long id) {
        log.info("Recebida requisição para buscar tarefa ID: {}", id);
        
        KitchenJobResponse response = kitchenJobService.findById(id);
        return ResponseEntity.ok(response);
    }
}