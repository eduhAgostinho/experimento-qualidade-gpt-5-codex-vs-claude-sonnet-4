package com.example.food_delivery.domain.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenStatus;
import com.example.food_delivery.domain.repository.KitchenJobRepository;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KitchenService {

    private final KitchenJobRepository kitchenJobRepository;

    public KitchenService(KitchenJobRepository kitchenJobRepository) {
        this.kitchenJobRepository = kitchenJobRepository;
    }

    @Transactional(readOnly = true)
    public List<KitchenJob> listJobs() {
        return kitchenJobRepository.findAll().stream()
                .sorted(Comparator.comparing(KitchenJob::getStatus)
                        .thenComparing(KitchenJob::getCreatedAt))
                .toList();
    }

    @Transactional
    public KitchenJob startJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa de cozinha não encontrada"));
        if (job.getStatus() != KitchenStatus.NA_FILA) {
            throw new BusinessException("Somente tarefas NA_FILA podem ser iniciadas");
        }
        job.setStatus(KitchenStatus.EM_PREPARO);
        job.setStartedAt(OffsetDateTime.now());
        return kitchenJobRepository.save(job);
    }

    @Transactional
    public KitchenJob finishJob(Long jobId) {
        KitchenJob job = kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa de cozinha não encontrada"));
        if (job.getStatus() != KitchenStatus.EM_PREPARO) {
            throw new BusinessException("Somente tarefas EM_PREPARO podem ser finalizadas");
        }
        job.setStatus(KitchenStatus.PRONTO);
        job.setFinishedAt(OffsetDateTime.now());
        return kitchenJobRepository.save(job);
    }
}
