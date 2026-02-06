package com.example.food_delivery.service;

import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.entity.KitchenJob;
import com.example.food_delivery.enums.KitchenJobStatus;
import com.example.food_delivery.mapper.EntityMapper;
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
    private final EntityMapper entityMapper;
    
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> getAllKitchenJobs() {
        return kitchenJobRepository.findAll().stream()
                .map(entityMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> getKitchenJobsByStatus(KitchenJobStatus status) {
        return kitchenJobRepository.findByStatusOrderByCreatedAtAsc(status).stream()
                .map(entityMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    public KitchenJobResponse startKitchenJob(Long id) {
        KitchenJob job = kitchenJobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa da cozinha não encontrada com ID: " + id));
        
        if (!job.canStart()) {
            throw new IllegalArgumentException("Tarefa não pode ser iniciada. Status atual: " + job.getStatus());
        }
        
        job.start();
        KitchenJob savedJob = kitchenJobRepository.save(job);
        return entityMapper.toResponse(savedJob);
    }
    
    public KitchenJobResponse finishKitchenJob(Long id) {
        KitchenJob job = kitchenJobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa da cozinha não encontrada com ID: " + id));
        
        if (!job.canFinish()) {
            throw new IllegalArgumentException("Tarefa não pode ser finalizada. Status atual: " + job.getStatus());
        }
        
        job.finish();
        KitchenJob savedJob = kitchenJobRepository.save(job);
        return entityMapper.toResponse(savedJob);
    }
}