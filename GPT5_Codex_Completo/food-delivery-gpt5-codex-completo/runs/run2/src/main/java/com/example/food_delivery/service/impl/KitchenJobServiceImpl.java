package com.example.food_delivery.service.impl;

import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.repository.KitchenJobRepository;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.NotFoundException;
import com.example.food_delivery.service.KitchenJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class KitchenJobServiceImpl implements KitchenJobService {

    private final KitchenJobRepository kitchenJobRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<KitchenJob> findAll() {
        return kitchenJobRepository.findAll();
    }

    @Override
    public KitchenJob startJob(Long jobId) {
        KitchenJob job = findJob(jobId);
        if (job.getStatus() != KitchenJobStatus.NA_FILA) {
            throw new BusinessException("Somente tarefas na fila podem ser iniciadas");
        }
    job.markStarted(clock);
        return kitchenJobRepository.save(job);
    }

    @Override
    public KitchenJob finishJob(Long jobId) {
        KitchenJob job = findJob(jobId);
        if (job.getStatus() != KitchenJobStatus.EM_PREPARO) {
            throw new BusinessException("Somente tarefas em preparo podem ser finalizadas");
        }
    job.markFinished(clock);
        return kitchenJobRepository.save(job);
    }

    private KitchenJob findJob(Long jobId) {
        return kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Tarefa de cozinha não encontrada"));
    }
}
