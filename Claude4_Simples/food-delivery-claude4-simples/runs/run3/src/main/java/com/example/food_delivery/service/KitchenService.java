package com.example.food_delivery.service;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.entity.KitchenJob;
import com.example.food_delivery.enums.KitchenJobStatus;
import com.example.food_delivery.repository.KitchenJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class KitchenService {
    
    private final KitchenJobRepository kitchenJobRepository;
    
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> getAllJobs() {
        return kitchenJobRepository.findAll().stream()
                .map(this::toKitchenJobResponse)
                .collect(Collectors.toList());
    }
    
    public KitchenJobResponse startJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Kitchen job not found with id: " + jobId));
        
        if (job.getStatus() != KitchenJobStatus.NA_FILA) {
            throw new IllegalStateException("Job can only be started from NA_FILA status");
        }
        
        job.setStatus(KitchenJobStatus.EM_PREPARO);
        job.setStartedAt(LocalDateTime.now());
        
        KitchenJob savedJob = kitchenJobRepository.save(job);
        return toKitchenJobResponse(savedJob);
    }
    
    public KitchenJobResponse finishJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Kitchen job not found with id: " + jobId));
        
        if (job.getStatus() != KitchenJobStatus.EM_PREPARO) {
            throw new IllegalStateException("Job can only be finished from EM_PREPARO status");
        }
        
        job.setStatus(KitchenJobStatus.PRONTO);
        job.setFinishedAt(LocalDateTime.now());
        
        KitchenJob savedJob = kitchenJobRepository.save(job);
        return toKitchenJobResponse(savedJob);
    }
    
    private KitchenJobResponse toKitchenJobResponse(KitchenJob job) {
        KitchenJobResponse response = new KitchenJobResponse();
        response.setId(job.getId());
        response.setOrderId(job.getOrder().getId());
        response.setStatus(job.getStatus());
        response.setNotes(job.getNotes());
        response.setCreatedAt(job.getCreatedAt());
        response.setUpdatedAt(job.getUpdatedAt());
        response.setStartedAt(job.getStartedAt());
        response.setFinishedAt(job.getFinishedAt());
        return response;
    }
}