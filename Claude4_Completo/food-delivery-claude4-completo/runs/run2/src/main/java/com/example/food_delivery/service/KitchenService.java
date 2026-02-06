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
 * Service class for Kitchen operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class KitchenService {

    private final KitchenJobRepository kitchenJobRepository;

    /**
     * Finds all kitchen jobs ordered by creation time
     * @return List of KitchenJobResponse
     */
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> findAllKitchenJobs() {
        log.info("Finding all kitchen jobs");
        
        List<KitchenJob> jobs = kitchenJobRepository.findAllOrderedByCreatedAt();
        return jobs.stream()
                .map(this::mapToKitchenJobResponse)
                .collect(Collectors.toList());
    }

    /**
     * Finds kitchen jobs by status
     * @param status The kitchen job status
     * @return List of KitchenJobResponse
     */
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> findKitchenJobsByStatus(KitchenJobStatus status) {
        log.info("Finding kitchen jobs by status: {}", status);
        
        List<KitchenJob> jobs = kitchenJobRepository.findByStatusOrderByCreatedAtAsc(status);
        return jobs.stream()
                .map(this::mapToKitchenJobResponse)
                .collect(Collectors.toList());
    }

    /**
     * Starts preparation of a kitchen job
     * @param jobId The kitchen job ID
     * @return Updated KitchenJobResponse
     */
    public KitchenJobResponse startKitchenJob(Long jobId) {
        log.info("Starting kitchen job ID: {}", jobId);
        
        KitchenJob job = findKitchenJobEntityById(jobId);
        
        if (!job.startPreparation()) {
            throw new BusinessException("Kitchen job cannot be started. " +
                "Job must be in NA_FILA status. Current status: " + job.getStatus());
        }
        
        KitchenJob savedJob = kitchenJobRepository.save(job);
        log.info("Kitchen job started successfully with ID: {}", savedJob.getId());
        
        return mapToKitchenJobResponse(savedJob);
    }

    /**
     * Finishes preparation of a kitchen job
     * @param jobId The kitchen job ID
     * @return Updated KitchenJobResponse
     */
    public KitchenJobResponse finishKitchenJob(Long jobId) {
        log.info("Finishing kitchen job ID: {}", jobId);
        
        KitchenJob job = findKitchenJobEntityById(jobId);
        
        if (!job.finishPreparation()) {
            throw new BusinessException("Kitchen job cannot be finished. " +
                "Job must be in EM_PREPARO status. Current status: " + job.getStatus());
        }
        
        KitchenJob savedJob = kitchenJobRepository.save(job);
        log.info("Kitchen job finished successfully with ID: {}", savedJob.getId());
        
        return mapToKitchenJobResponse(savedJob);
    }

    /**
     * Gets kitchen statistics
     * @return Kitchen statistics object
     */
    @Transactional(readOnly = true)
    public KitchenStatistics getKitchenStatistics() {
        log.info("Getting kitchen statistics");
        
        long inQueue = kitchenJobRepository.countByStatus(KitchenJobStatus.NA_FILA);
        long inPreparation = kitchenJobRepository.countByStatus(KitchenJobStatus.EM_PREPARO);
        long ready = kitchenJobRepository.countByStatus(KitchenJobStatus.PRONTO);
        
        return KitchenStatistics.builder()
                .jobsInQueue(inQueue)
                .jobsInPreparation(inPreparation)
                .jobsReady(ready)
                .totalJobs(inQueue + inPreparation + ready)
                .build();
    }

    /**
     * Finds a kitchen job entity by ID (for internal use)
     * @param id The kitchen job ID
     * @return KitchenJob entity
     * @throws ResourceNotFoundException if kitchen job not found
     */
    private KitchenJob findKitchenJobEntityById(Long id) {
        return kitchenJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen job not found with ID: " + id));
    }

    /**
     * Maps KitchenJob entity to KitchenJobResponse DTO
     * @param kitchenJob The KitchenJob entity
     * @return KitchenJobResponse DTO
     */
    private KitchenJobResponse mapToKitchenJobResponse(KitchenJob kitchenJob) {
        return KitchenJobResponse.builder()
                .id(kitchenJob.getId())
                .orderId(kitchenJob.getOrder().getId())
                .status(kitchenJob.getStatus())
                .createdAt(kitchenJob.getCreatedAt())
                .updatedAt(kitchenJob.getUpdatedAt())
                .startedAt(kitchenJob.getStartedAt())
                .finishedAt(kitchenJob.getFinishedAt())
                .preparationTimeInMinutes(kitchenJob.getPreparationTimeInMinutes())
                .build();
    }

    /**
     * Kitchen statistics data class
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class KitchenStatistics {
        private long jobsInQueue;
        private long jobsInPreparation;
        private long jobsReady;
        private long totalJobs;
    }
}