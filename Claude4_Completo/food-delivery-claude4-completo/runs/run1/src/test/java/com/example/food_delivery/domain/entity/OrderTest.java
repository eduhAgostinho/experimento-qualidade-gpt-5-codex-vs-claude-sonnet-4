package com.example.food_delivery.domain.entity;

import com.example.food_delivery.domain.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

class OrderTest {

    private Order order;
    private Customer customer;
    private MenuItem menuItem;
    private OrderItem orderItem;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("João Silva")
                .email("joao@test.com")
                .customerType(CustomerType.REGULAR)
                .loyaltyPoints(BigDecimal.ZERO)
                .build();

        menuItem = MenuItem.builder()
                .id(1L)
                .name("Hambúrguer")
                .price(BigDecimal.valueOf(25.90))
                .available(true)
                .build();

        orderItem = OrderItem.builder()
                .id(1L)
                .menuItem(menuItem)
                .quantity(2)
                .unitPrice(BigDecimal.valueOf(25.90))
                .modifiers(new ArrayList<>())
                .build();

        order = Order.builder()
                .id(1L)
                .customer(customer)
                .status(OrderStatus.CRIADO)
                .deliveryType(DeliveryType.NORMAL)
                .paymentMethod(PaymentMethod.CASH)
                .items(new ArrayList<>())
                .deliveryFee(BigDecimal.valueOf(10.00))
                .discount(BigDecimal.ZERO)
                .paymentConfirmed(false)
                .build();
    }

    @Test
    void calculateTotalAmount_RegularCustomer_ShouldCalculateCorrectly() {
        // Given
        order.addItem(orderItem);

        // When
        order.calculateTotalAmount();

        // Then
        assertThat(order.getItemsTotal()).isEqualTo(BigDecimal.valueOf(51.80)); // 2 * 25.90
        assertThat(order.getDiscount()).isEqualTo(BigDecimal.ZERO); // No discount for order above R$30
        assertThat(order.getTotalAmount()).isEqualTo(BigDecimal.valueOf(61.80)); // 51.80 + 10.00 delivery
    }

    @Test
    void calculateTotalAmount_VIPCustomerWithDiscountAndFreeDelivery_ShouldCalculateCorrectly() {
        // Given
        customer.setCustomerType(CustomerType.VIP);
        order.addItem(orderItem);

        // When
        order.calculateTotalAmount();

        // Then
        assertThat(order.getItemsTotal()).isEqualTo(BigDecimal.valueOf(51.80));
        assertThat(order.getDiscount()).isEqualTo(BigDecimal.valueOf(2.59)); // 5% of 51.80
        assertThat(order.getTotalAmount()).isEqualTo(BigDecimal.valueOf(49.21)); // 51.80 - 2.59 + 0 (free delivery)
    }

    @Test
    void calculateTotalAmount_VIPPlusCustomerWithDiscountAndFreeDelivery_ShouldCalculateCorrectly() {
        // Given
        customer.setCustomerType(CustomerType.VIP_PLUS);
        order.addItem(orderItem);

        // When
        order.calculateTotalAmount();

        // Then
        assertThat(order.getItemsTotal()).isEqualTo(BigDecimal.valueOf(51.80));
        assertThat(order.getDiscount()).isEqualTo(BigDecimal.valueOf(5.18)); // 10% of 51.80
        assertThat(order.getTotalAmount()).isEqualTo(BigDecimal.valueOf(46.62)); // 51.80 - 5.18 + 0 (free delivery)
    }

    @Test
    void calculateTotalAmount_OrderBelowThirty_ShouldNotApplyDiscount() {
        // Given
        OrderItem smallItem = OrderItem.builder()
                .menuItem(menuItem)
                .quantity(1)
                .unitPrice(BigDecimal.valueOf(20.00))
                .modifiers(new ArrayList<>())
                .build();
        customer.setCustomerType(CustomerType.VIP);
        order.addItem(smallItem);

        // When
        order.calculateTotalAmount();

        // Then
        assertThat(order.getItemsTotal()).isEqualTo(BigDecimal.valueOf(20.00));
        assertThat(order.getDiscount()).isEqualTo(BigDecimal.ZERO); // No discount for orders <= R$30
        assertThat(order.getTotalAmount()).isEqualTo(BigDecimal.valueOf(20.00)); // 20.00 - 0 + 0 (free delivery)
    }

    @Test
    void dispatch_ValidOrder_ShouldUpdateStatusAndTimestamp() {
        // Given
        KitchenJob kitchenJob = KitchenJob.builder()
                .id(1L)
                .order(order)
                .status(KitchenJobStatus.PRONTO)
                .build();
        order.setKitchenJob(kitchenJob);

        // When
        order.dispatch();

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.SAIU_PARA_ENTREGA);
        assertThat(order.getDispatchedAt()).isNotNull();
    }

    @Test
    void dispatch_OrderNotCreated_ShouldThrowException() {
        // Given
        order.setStatus(OrderStatus.ENTREGUE);

        // When & Then
        assertThatThrownBy(() -> order.dispatch())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Only orders with status CRIADO can be dispatched");
    }

    @Test
    void dispatch_KitchenJobNotReady_ShouldThrowException() {
        // Given
        KitchenJob kitchenJob = KitchenJob.builder()
                .id(1L)
                .order(order)
                .status(KitchenJobStatus.EM_PREPARO)
                .build();
        order.setKitchenJob(kitchenJob);

        // When & Then
        assertThatThrownBy(() -> order.dispatch())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Order cannot be dispatched until kitchen job is ready");
    }

    @Test
    void deliver_ValidOrder_ShouldUpdateStatusConfirmPaymentAndAddLoyaltyPoints() {
        // Given
        order.setStatus(OrderStatus.SAIU_PARA_ENTREGA);
        order.setTotalAmount(BigDecimal.valueOf(100.00));
        order.setPaymentMethod(PaymentMethod.CASH);

        // When
        order.deliver();

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.ENTREGUE);
        assertThat(order.getDeliveredAt()).isNotNull();
        assertThat(order.getPaymentConfirmed()).isTrue();
        assertThat(customer.getLoyaltyPoints()).isEqualTo(BigDecimal.valueOf(10)); // 1 point per R$10
    }

    @Test
    void deliver_OrderNotDispatched_ShouldThrowException() {
        // Given
        order.setStatus(OrderStatus.CRIADO);

        // When & Then
        assertThatThrownBy(() -> order.deliver())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Only dispatched orders can be delivered");
    }

    @Test
    void validateExpressDelivery_RegularCustomerWithExpress_ShouldThrowException() {
        // Given
        order.setDeliveryType(DeliveryType.EXPRESS);
        customer.setCustomerType(CustomerType.REGULAR);

        // When & Then
        assertThatThrownBy(() -> order.validateExpressDelivery())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Express delivery is only available for VIP and VIP+ customers");
    }

    @Test
    void validateExpressDelivery_VIPCustomerWithExpress_ShouldNotThrowException() {
        // Given
        order.setDeliveryType(DeliveryType.EXPRESS);
        customer.setCustomerType(CustomerType.VIP);

        // When & Then
        assertThatCode(() -> order.validateExpressDelivery()).doesNotThrowAnyException();
    }

    @Test
    void validateExpressDelivery_NormalDelivery_ShouldNotThrowException() {
        // Given
        order.setDeliveryType(DeliveryType.NORMAL);
        customer.setCustomerType(CustomerType.REGULAR);

        // When & Then
        assertThatCode(() -> order.validateExpressDelivery()).doesNotThrowAnyException();
    }
}