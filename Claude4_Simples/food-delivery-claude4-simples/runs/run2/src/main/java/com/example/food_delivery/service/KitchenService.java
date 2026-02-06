package com.example.food_delivery.service;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.entity.KitchenJob;
import com.example.food_delivery.repository.KitchenJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class KitchenService {

    private final KitchenJobRepository kitchenJobRepository;

    @Transactional(readOnly = true)
    public List<KitchenJobResponse> getAllKitchenJobs() {
        return kitchenJobRepository.findAllOrderByCreatedAtAsc().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    public KitchenJobResponse startJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
            .orElseThrow(() -> new IllegalArgumentException("Tarefa da cozinha não encontrada"));

        job.startPreparation();
        KitchenJob savedJob = kitchenJobRepository.save(job);
        return convertToResponse(savedJob);
    }

    public KitchenJobResponse finishJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
            .orElseThrow(() -> new IllegalArgumentException("Tarefa da cozinha não encontrada"));

        job.finish();
        KitchenJob savedJob = kitchenJobRepository.save(job);
        return convertToResponse(savedJob);
    }

    private KitchenJobResponse convertToResponse(KitchenJob job) {
        KitchenJobResponse response = new KitchenJobResponse();
        response.setId(job.getId());
        response.setOrderId(job.getOrder().getId());
        response.setStatus(job.getStatus());
        response.setCreatedAt(job.getCreatedAt());
        response.setUpdatedAt(job.getUpdatedAt());
        response.setStartedAt(job.getStartedAt());
        response.setFinishedAt(job.getFinishedAt());
        response.setNotes(job.getNotes());
        return response;
    }
}