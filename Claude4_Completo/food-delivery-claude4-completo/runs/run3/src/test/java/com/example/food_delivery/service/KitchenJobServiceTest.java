package com.example.food_delivery.service;

import com.example.food_delivery.domain.entity.KitchenJob;
import com.example.food_delivery.domain.entity.Order;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.dto.response.KitchenJobResponse;
import com.example.food_delivery.exception.BusinessException;
import com.example.food_delivery.exception.ResourceNotFoundException;
import com.example.food_delivery.repository.KitchenJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenJobService Tests")
class KitchenJobServiceTest {

    @Mock
    private KitchenJobRepository kitchenJobRepository;

    @InjectMocks
    private KitchenJobService kitchenJobService;

    private KitchenJob kitchenJob;
    private Order order;

    @BeforeEach
    void setUp() {
        order = Order.builder()
                .id(1L)
                .build();

        kitchenJob = KitchenJob.builder()
                .id(1L)
                .order(order)
                .status(KitchenJobStatus.NA_FILA)
                .estimatedPreparationTimeMinutes(20)
                .priorityLevel(1)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Deve listar todas as tarefas ordenadas por prioridade")
    void shouldFindAllJobsOrderedByPriority() {
        // Given
        List<KitchenJob> jobs = List.of(kitchenJob);
        when(kitchenJobRepository.findAllOrderByPriorityAndCreatedAt()).thenReturn(jobs);

        // When
        List<KitchenJobResponse> response = kitchenJobService.findAllJobs();

        // Then
        assertThat(response).hasSize(1);
        assertThat(response.get(0).getId()).isEqualTo(kitchenJob.getId());
        assertThat(response.get(0).getStatus()).isEqualTo(KitchenJobStatus.NA_FILA);

        verify(kitchenJobRepository).findAllOrderByPriorityAndCreatedAt();
    }

    @Test
    @DisplayName("Deve listar tarefas na fila")
    void shouldFindQueuedJobs() {
        // Given
        List<KitchenJob> jobs = List.of(kitchenJob);
        when(kitchenJobRepository.findQueuedJobsOrderByPriority()).thenReturn(jobs);

        // When
        List<KitchenJobResponse> response = kitchenJobService.findQueuedJobs();

        // Then
        assertThat(response).hasSize(1);
        assertThat(response.get(0).getStatus()).isEqualTo(KitchenJobStatus.NA_FILA);

        verify(kitchenJobRepository).findQueuedJobsOrderByPriority();
    }

    @Test
    @DisplayName("Deve listar tarefas em preparo")
    void shouldFindJobsInPreparation() {
        // Given
        KitchenJob jobInPreparation = KitchenJob.builder()
                .id(2L)
                .order(order)
                .status(KitchenJobStatus.EM_PREPARO)
                .startedAt(LocalDateTime.now())
                .build();

        List<KitchenJob> jobs = List.of(jobInPreparation);
        when(kitchenJobRepository.findByStatusOrderByStartedAtAsc(KitchenJobStatus.EM_PREPARO))
                .thenReturn(jobs);

        // When
        List<KitchenJobResponse> response = kitchenJobService.findJobsInPreparation();

        // Then
        assertThat(response).hasSize(1);
        assertThat(response.get(0).getStatus()).isEqualTo(KitchenJobStatus.EM_PREPARO);

        verify(kitchenJobRepository).findByStatusOrderByStartedAtAsc(KitchenJobStatus.EM_PREPARO);
    }

    @Test
    @DisplayName("Deve iniciar tarefa com sucesso")
    void shouldStartJobSuccessfully() {
        // Given
        when(kitchenJobRepository.findById(1L)).thenReturn(Optional.of(kitchenJob));
        when(kitchenJobRepository.save(any(KitchenJob.class))).thenAnswer(invocation -> {
            KitchenJob job = invocation.getArgument(0);
            job.setStatus(KitchenJobStatus.EM_PREPARO);
            job.setStartedAt(LocalDateTime.now());
            return job;
        });

        // When
        KitchenJobResponse response = kitchenJobService.startJob(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(KitchenJobStatus.EM_PREPARO);
        assertThat(response.getStartedAt()).isNotNull();

        verify(kitchenJobRepository).findById(1L);
        verify(kitchenJobRepository).save(any(KitchenJob.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar iniciar tarefa que não está na fila")
    void shouldThrowExceptionWhenStartingJobNotInQueue() {
        // Given
        kitchenJob.setStatus(KitchenJobStatus.EM_PREPARO);
        when(kitchenJobRepository.findById(1L)).thenReturn(Optional.of(kitchenJob));

        // When & Then
        assertThatThrownBy(() -> kitchenJobService.startJob(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Tarefa só pode ser iniciada se estiver NA_FILA");

        verify(kitchenJobRepository).findById(1L);
        verify(kitchenJobRepository, never()).save(any(KitchenJob.class));
    }

    @Test
    @DisplayName("Deve finalizar tarefa com sucesso")
    void shouldFinishJobSuccessfully() {
        // Given
        kitchenJob.setStatus(KitchenJobStatus.EM_PREPARO);
        kitchenJob.setStartedAt(LocalDateTime.now());
        
        when(kitchenJobRepository.findById(1L)).thenReturn(Optional.of(kitchenJob));
        when(kitchenJobRepository.save(any(KitchenJob.class))).thenAnswer(invocation -> {
            KitchenJob job = invocation.getArgument(0);
            job.setStatus(KitchenJobStatus.PRONTO);
            job.setFinishedAt(LocalDateTime.now());
            return job;
        });

        // When
        KitchenJobResponse response = kitchenJobService.finishJob(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(KitchenJobStatus.PRONTO);
        assertThat(response.getFinishedAt()).isNotNull();

        verify(kitchenJobRepository).findById(1L);
        verify(kitchenJobRepository).save(any(KitchenJob.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar finalizar tarefa que não está em preparo")
    void shouldThrowExceptionWhenFinishingJobNotInPreparation() {
        // Given
        when(kitchenJobRepository.findById(1L)).thenReturn(Optional.of(kitchenJob));

        // When & Then
        assertThatThrownBy(() -> kitchenJobService.finishJob(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Tarefa só pode ser finalizada se estiver EM_PREPARO");

        verify(kitchenJobRepository).findById(1L);
        verify(kitchenJobRepository, never()).save(any(KitchenJob.class));
    }

    @Test
    @DisplayName("Deve buscar tarefa por ID com sucesso")
    void shouldFindJobByIdSuccessfully() {
        // Given
        when(kitchenJobRepository.findById(1L)).thenReturn(Optional.of(kitchenJob));

        // When
        KitchenJobResponse response = kitchenJobService.findById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(kitchenJob.getId());
        assertThat(response.getOrderId()).isEqualTo(order.getId());

        verify(kitchenJobRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção quando tarefa não encontrada")
    void shouldThrowExceptionWhenJobNotFound() {
        // Given
        when(kitchenJobRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> kitchenJobService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Tarefa da cozinha não encontrado(a) com id: 1");

        verify(kitchenJobRepository).findById(1L);
    }
}