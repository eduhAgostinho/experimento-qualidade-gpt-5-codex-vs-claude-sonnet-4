package com.example.food_delivery.service;

import com.example.food_delivery.domain.exception.BusinessException;
import com.example.food_delivery.domain.exception.ResourceNotFoundException;
import com.example.food_delivery.domain.model.KitchenJob;
import com.example.food_delivery.domain.model.KitchenJobStatus;
import com.example.food_delivery.domain.repository.KitchenJobRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class KitchenService {

    private final KitchenJobRepository kitchenJobRepository;

    public KitchenService(KitchenJobRepository kitchenJobRepository) {
        this.kitchenJobRepository = kitchenJobRepository;
    }

    public List<KitchenJob> listJobs() {
        return kitchenJobRepository.findAll();
    }

    public KitchenJob startJob(Long jobId) {
        KitchenJob job = findById(jobId);
        if (job.getStatus() != KitchenJobStatus.NA_FILA) {
            throw new BusinessException("Only jobs NA_FILA can be started");
        }
        job.start();
        return kitchenJobRepository.save(job);
    }

    public KitchenJob finishJob(Long jobId) {
        KitchenJob job = findById(jobId);
        if (job.getStatus() != KitchenJobStatus.EM_PREPARO) {
            throw new BusinessException("Only jobs EM_PREPARO can be finished");
        }
        job.finish();
        return kitchenJobRepository.save(job);
    }

    public KitchenJob findById(Long jobId) {
        return kitchenJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen job not found with id " + jobId));
    }
}
