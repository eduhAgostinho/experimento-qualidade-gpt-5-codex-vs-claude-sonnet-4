package com.example.food_delivery.service.kitchen;

import com.example.food_delivery.domain.kitchen.KitchenJob;
import com.example.food_delivery.domain.kitchen.KitchenJobRepository;
import com.example.food_delivery.domain.kitchen.KitchenJobStatus;
import com.example.food_delivery.shared.exception.BusinessException;
import com.example.food_delivery.shared.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class KitchenService {

    private final KitchenJobRepository kitchenJobRepository;

    public KitchenService(KitchenJobRepository kitchenJobRepository) {
        this.kitchenJobRepository = kitchenJobRepository;
    }

    @Transactional(readOnly = true)
    public List<KitchenJob> listJobs() {
        return kitchenJobRepository.findAll();
    }

    public KitchenJob startJob(UUID jobId) {
        KitchenJob job = getJob(jobId);
        if (job.getStatus() != KitchenJobStatus.NA_FILA) {
            throw new BusinessException("Only jobs in queue can be started");
        }
        job.start();
        return kitchenJobRepository.save(job);
    }

    public KitchenJob finishJob(UUID jobId) {
        KitchenJob job = getJob(jobId);
        if (job.getStatus() != KitchenJobStatus.EM_PREPARO) {
            throw new BusinessException("Only jobs in preparation can be finished");
        }
        job.finish();
        return kitchenJobRepository.save(job);
    }

    private KitchenJob getJob(UUID jobId) {
        return kitchenJobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Kitchen job not found"));
    }
}
