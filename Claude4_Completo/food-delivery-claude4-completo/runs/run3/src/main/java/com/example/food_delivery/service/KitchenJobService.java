package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.KitchenJob;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.KitchenJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service para gerenciamento de tarefas da cozinha
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class KitchenJobService {

    private final KitchenJobRepository kitchenJobRepository;

    /**
     * Lista todas as tarefas da cozinha ordenadas por prioridade
     */
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> findAllJobs() {
        log.debug("Listando todas as tarefas da cozinha");
        
        return kitchenJobRepository.findAllOrderByPriorityAndCreatedAt()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lista tarefas na fila ordenadas por prioridade
     */
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> findQueuedJobs() {
        log.debug("Listando tarefas na fila");
        
        return kitchenJobRepository.findQueuedJobsOrderByPriority()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lista tarefas em preparo
     */
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> findJobsInPreparation() {
        log.debug("Listando tarefas em preparo");
        
        return kitchenJobRepository.findByStatusOrderByStartedAtAsc(KitchenJobStatus.EM_PREPARO)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Inicia preparo de uma tarefa
     */
    public KitchenJobResponse startJob(Long jobId) {
        log.info("Iniciando preparo da tarefa ID: {}", jobId);
        
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa da cozinha", "id", jobId));

        try {
            job.startPreparation();
            KitchenJob savedJob = kitchenJobRepository.save(job);
            
            log.info("Preparo iniciado com sucesso para tarefa ID: {}", jobId);
            return mapToResponse(savedJob);
        } catch (IllegalStateException e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * Finaliza preparo de uma tarefa
     */
    public KitchenJobResponse finishJob(Long jobId) {
        log.info("Finalizando preparo da tarefa ID: {}", jobId);
        
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa da cozinha", "id", jobId));

        try {
            job.finishPreparation();
            KitchenJob savedJob = kitchenJobRepository.save(job);
            
            log.info("Preparo finalizado com sucesso para tarefa ID: {}", jobId);
            return mapToResponse(savedJob);
        } catch (IllegalStateException e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * Busca tarefa por ID
     */
    @Transactional(readOnly = true)
    public KitchenJobResponse findById(Long id) {
        log.debug("Buscando tarefa da cozinha por ID: {}", id);
        
        KitchenJob job = kitchenJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa da cozinha", "id", id));
        
        return mapToResponse(job);
    }

    /**
     * Mapeia entidade para DTO de resposta
     */
    private KitchenJobResponse mapToResponse(KitchenJob job) {
        return KitchenJobResponse.builder()
                .id(job.getId())
                .orderId(job.getOrder().getId())
                .status(job.getStatus())
                .estimatedPreparationTimeMinutes(job.getEstimatedPreparationTimeMinutes())
                .priorityLevel(job.getPriorityLevel())
                .notes(job.getNotes())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .startedAt(job.getStartedAt())
                .finishedAt(job.getFinishedAt())
                .build();
    }
}