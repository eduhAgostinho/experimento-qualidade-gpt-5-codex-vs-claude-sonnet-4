package com.example.food_delivery.repository;

import com.example.food_delivery.domain.entity.KitchenJob;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para entidade KitchenJob
 */
@Repository
public interface KitchenJobRepository extends JpaRepository<KitchenJob, Long> {

    /**
     * Busca tarefas por status
     */
    List<KitchenJob> findByStatus(KitchenJobStatus status);

    /**
     * Busca tarefa por pedido
     */
    Optional<KitchenJob> findByOrderId(Long orderId);

    /**
     * Busca tarefas ordenadas por prioridade e data de criação
     */
    @Query("SELECT kj FROM KitchenJob kj ORDER BY kj.priorityLevel DESC, kj.createdAt ASC")
    List<KitchenJob> findAllOrderByPriorityAndCreatedAt();

    /**
     * Busca tarefas na fila ordenadas por prioridade
     */
    @Query("SELECT kj FROM KitchenJob kj WHERE kj.status = 'NA_FILA' ORDER BY kj.priorityLevel DESC, kj.createdAt ASC")
    List<KitchenJob> findQueuedJobsOrderByPriority();

    /**
     * Busca tarefas em preparo
     */
    List<KitchenJob> findByStatusOrderByStartedAtAsc(KitchenJobStatus status);
}