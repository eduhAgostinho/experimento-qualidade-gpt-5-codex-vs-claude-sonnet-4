package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.KitchenJob;
import com.example.food_delivery.domain.entity.Order;
import com.example.food_delivery.dto.response.KitchenJobResponse;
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
     * Creates a kitchen job for an order
     * @param order the order to create kitchen job for
     * @return kitchen job response
     */
    public KitchenJobResponse createKitchenJob(Order order) {
        log.info("Creating kitchen job for order ID: {}", order.getId());

        KitchenJob kitchenJob = KitchenJob.builder()
                .order(order)
                .build();

        KitchenJob savedKitchenJob = kitchenJobRepository.save(kitchenJob);
        order.setKitchenJob(savedKitchenJob);

        log.info("Kitchen job created successfully with ID: {}", savedKitchenJob.getId());

        return mapToResponse(savedKitchenJob);
    }

    /**
     * Retrieves all kitchen jobs
     * @return list of kitchen job responses
     */
    @Transactional(readOnly = true)
    public List<KitchenJobResponse> getAllKitchenJobs() {
        log.info("Retrieving all kitchen jobs");

        return kitchenJobRepository.findAllOrderByCreatedAtAsc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Starts preparation of a kitchen job
     * @param id kitchen job ID
     * @return kitchen job response
     */
    public KitchenJobResponse startKitchenJob(Long id) {
        log.info("Starting kitchen job with ID: {}", id);

        KitchenJob kitchenJob = kitchenJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen job not found with ID: " + id));

        kitchenJob.startPreparation();
        KitchenJob savedKitchenJob = kitchenJobRepository.save(kitchenJob);

        log.info("Kitchen job started successfully with ID: {}", savedKitchenJob.getId());

        return mapToResponse(savedKitchenJob);
    }

    /**
     * Finishes preparation of a kitchen job
     * @param id kitchen job ID
     * @return kitchen job response
     */
    public KitchenJobResponse finishKitchenJob(Long id) {
        log.info("Finishing kitchen job with ID: {}", id);

        KitchenJob kitchenJob = kitchenJobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen job not found with ID: " + id));

        kitchenJob.finishPreparation();
        KitchenJob savedKitchenJob = kitchenJobRepository.save(kitchenJob);

        log.info("Kitchen job finished successfully with ID: {}", savedKitchenJob.getId());

        return mapToResponse(savedKitchenJob);
    }

    /**
     * Maps KitchenJob entity to KitchenJobResponse DTO
     * @param kitchenJob kitchen job entity
     * @return kitchen job response DTO
     */
    private KitchenJobResponse mapToResponse(KitchenJob kitchenJob) {
        return KitchenJobResponse.builder()
                .id(kitchenJob.getId())
                .orderId(kitchenJob.getOrder().getId())
                .status(kitchenJob.getStatus())
                .createdAt(kitchenJob.getCreatedAt())
                .startedAt(kitchenJob.getStartedAt())
                .finishedAt(kitchenJob.getFinishedAt())
                .notes(kitchenJob.getNotes())
                .estimatedPreparationTime(kitchenJob.getEstimatedPreparationTime())
                .build();
    }
}