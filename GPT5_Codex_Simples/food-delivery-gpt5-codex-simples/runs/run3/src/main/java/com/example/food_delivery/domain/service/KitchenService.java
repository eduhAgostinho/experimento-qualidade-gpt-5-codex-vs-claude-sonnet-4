package com.example.food_delivery.domain.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenJobStatus;
import com.example.food_delivery.domain.repository.KitchenJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class KitchenService {

    private final KitchenJobRepository kitchenJobRepository;

    public KitchenService(KitchenJobRepository kitchenJobRepository) {
        this.kitchenJobRepository = kitchenJobRepository;
    }

    @Transactional(readOnly = true)
    public List<KitchenJob> listJobs() {
        return kitchenJobRepository.findAll();
    }

    @Transactional
    public KitchenJob startJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa da cozinha não encontrada"));

        if (job.getStatus() != KitchenJobStatus.NA_FILA) {
            throw new BusinessException("A tarefa só pode ser iniciada quando estiver NA_FILA.");
        }

        job.setStatus(KitchenJobStatus.EM_PREPARO);
        job.setStartedAt(OffsetDateTime.now());
        return kitchenJobRepository.save(job);
    }

    @Transactional
    public KitchenJob finishJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa da cozinha não encontrada"));

        if (job.getStatus() != KitchenJobStatus.EM_PREPARO) {
            throw new BusinessException("A tarefa só pode ser finalizada quando estiver EM_PREPARO.");
        }

        job.setStatus(KitchenJobStatus.PRONTO);
        job.setFinishedAt(OffsetDateTime.now());
        return kitchenJobRepository.save(job);
    }
}
