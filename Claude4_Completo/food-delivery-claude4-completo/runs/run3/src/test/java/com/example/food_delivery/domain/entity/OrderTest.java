package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.DeliveryType;
import com.example.food_delivery.domain.enums.KitchenJobStatus;
import com.example.food_delivery.domain.enums.OrderStatus;
import com.example.food_delivery.domain.enums.LoyaltyTier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Order Entity Tests")
class OrderTest {

    private Order order;
    private Customer customer;
    private KitchenJob kitchenJob;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .loyaltyTier(LoyaltyTier.VIP)
                .build();

        kitchenJob = KitchenJob.builder()
                .id(1L)
                .status(KitchenJobStatus.PRONTO)
                .build();

        order = Order.builder()
                .id(1L)
                .customer(customer)
                .status(OrderStatus.CRIADO)
                .deliveryType(DeliveryType.NORMAL)
                .subtotal(new BigDecimal("50.00"))
                .shippingFee(new BigDecimal("10.00"))
                .discountAmount(BigDecimal.ZERO)
                .loyaltyPointsUsed(BigDecimal.ZERO)
                .kitchenJob(kitchenJob)
                .build();
    }

    @Test
    @DisplayName("Deve calcular valor total do pedido")
    void shouldCalculateTotalAmount() {
        // When
        order.calculateTotalAmount();

        // Then
        BigDecimal expectedTotal = new BigDecimal("60.00"); // 50 + 10 - 0 - 0
        assertThat(order.getTotalAmount()).isEqualByComparingTo(expectedTotal);
    }

    @Test
    @DisplayName("Deve calcular valor total com desconto")
    void shouldCalculateTotalAmountWithDiscount() {
        // Given
        order.setDiscountAmount(new BigDecimal("5.00"));

        // When
        order.calculateTotalAmount();

        // Then
        BigDecimal expectedTotal = new BigDecimal("55.00"); // 50 + 10 - 5 - 0
        assertThat(order.getTotalAmount()).isEqualByComparingTo(expectedTotal);
    }

    @Test
    @DisplayName("Deve calcular valor total com pontos de fidelidade")
    void shouldCalculateTotalAmountWithLoyaltyPoints() {
        // Given
        order.setLoyaltyPointsUsed(new BigDecimal("10.00"));

        // When
        order.calculateTotalAmount();

        // Then
        BigDecimal expectedTotal = new BigDecimal("50.00"); // 50 + 10 - 0 - 10
        assertThat(order.getTotalAmount()).isEqualByComparingTo(expectedTotal);
    }

    @Test
    @DisplayName("Total não deve ser negativo")
    void shouldNotHaveNegativeTotal() {
        // Given
        order.setLoyaltyPointsUsed(new BigDecimal("100.00"));

        // When
        order.calculateTotalAmount();

        // Then
        assertThat(order.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Deve despachar pedido com sucesso")
    void shouldDispatchOrderSuccessfully() {
        // When
        order.dispatch();

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.SAIU_PARA_ENTREGA);
        assertThat(order.getDispatchedAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve lançar exceção ao despachar pedido com status diferente de CRIADO")
    void shouldThrowExceptionWhenDispatchingNonCreatedOrder() {
        // Given
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);

        // When & Then
        assertThatThrownBy(() -> order.dispatch())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Pedido só pode ser despachado se estiver com status CRIADO");
    }

    @Test
    @DisplayName("Deve lançar exceção ao despachar pedido sem tarefa da cozinha pronta")
    void shouldThrowExceptionWhenDispatchingOrderWithoutReadyKitchenJob() {
        // Given
        kitchenJob.setStatus(KitchenJobStatus.EM_PREPARO);

        // When & Then
        assertThatThrownBy(() -> order.dispatch())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Pedido só pode ser despachado quando a tarefa da cozinha estiver PRONTO");
    }

    @Test
    @DisplayName("Deve entregar pedido com sucesso")
    void shouldDeliverOrderSuccessfully() {
        // Given
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);

        // When
        order.deliver();

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ENTREGUE);
        assertThat(order.getDeliveredAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve lançar exceção ao entregar pedido com status diferente de SAIU_PARA_ENTREGA")
    void shouldThrowExceptionWhenDeliveringNonDispatchedOrder() {
        // When & Then
        assertThatThrownBy(() -> order.deliver())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Pedido só pode ser entregue se estiver com status SAIU_PARA_ENTREGA");
    }

    @Test
    @DisplayName("Deve calcular pontos de fidelidade ganhos")
    void shouldCalculateLoyaltyPointsEarned() {
        // Given
        order.setStatus(OrderStatus.ENTREGUE);
        order.setTotalAmount(new BigDecimal("55.00"));

        // When
        BigDecimal pointsEarned = order.calculateLoyaltyPointsEarned();

        // Then
        assertThat(pointsEarned).isEqualByComparingTo(new BigDecimal("5")); // 55/10 = 5.5 -> 5
    }

    @Test
    @DisplayName("Não deve calcular pontos para pedido não entregue")
    void shouldNotCalculatePointsForNonDeliveredOrder() {
        // Given
        order.setTotalAmount(new BigDecimal("55.00"));

        // When
        BigDecimal pointsEarned = order.calculateLoyaltyPointsEarned();

        // Then
        assertThat(pointsEarned).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Cliente VIP pode usar entrega expressa")
    void shouldAllowExpressDeliveryForVipCustomer() {
        // When & Then
        assertThat(order.canUseExpressDelivery()).isTrue();
    }

    @Test
    @DisplayName("Cliente normal não pode usar entrega expressa")
    void shouldNotAllowExpressDeliveryForNormalCustomer() {
        // Given
        customer.setLoyaltyTier(LoyaltyTier.NORMAL);

        // When & Then
        assertThat(order.canUseExpressDelivery()).isFalse();
    }
}