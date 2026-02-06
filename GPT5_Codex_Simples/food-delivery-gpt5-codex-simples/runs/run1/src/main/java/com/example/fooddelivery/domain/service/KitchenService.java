package com.example.fooddelivery.domain.service;

import com.example.fooddelivery.api.dto.response.KitchenJobResponse;
import com.example.fooddelivery.domain.model.KitchenJob;
import com.example.fooddelivery.domain.model.enumtype.KitchenJobStatus;
import com.example.fooddelivery.domain.repository.KitchenJobRepository;
import com.example.fooddelivery.domain.service.exception.BusinessException;
import com.example.fooddelivery.domain.service.exception.ResourceNotFoundException;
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
    public List<KitchenJobResponse> listJobs() {
        return kitchenJobRepository.findAll().stream()
                .map(job -> new KitchenJobResponse(job.getId(), job.getStatus()))
                .toList();
    }

    @Transactional
    public KitchenJobResponse start(Long id) {
        KitchenJob job = fetchJob(id);
        if (job.getStatus() != KitchenJobStatus.NA_FILA) {
            throw new BusinessException("Tarefa da cozinha deve estar 'NA_FILA' para iniciar o preparo");
        }
        job.setStatus(KitchenJobStatus.EM_PREPARO);
        KitchenJob saved = kitchenJobRepository.save(job);
        return new KitchenJobResponse(saved.getId(), saved.getStatus());
    }

    @Transactional
    public KitchenJobResponse finish(Long id) {
        KitchenJob job = fetchJob(id);
        if (job.getStatus() != KitchenJobStatus.EM_PREPARO) {
            throw new BusinessException("Tarefa da cozinha deve estar 'EM_PREPARO' para ser finalizada");
        }
        job.setStatus(KitchenJobStatus.PRONTO);
        KitchenJob saved = kitchenJobRepository.save(job);
        return new KitchenJobResponse(saved.getId(), saved.getStatus());
    }

    @Transactional(readOnly = true)
    public KitchenJob fetchJob(Long id) {
        return kitchenJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa da cozinha não encontrada"));
    }
}
