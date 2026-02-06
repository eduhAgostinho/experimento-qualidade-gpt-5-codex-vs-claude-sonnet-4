package com.example.food_delivery.api.dto;

import com.example.food_delivery.domain.model.DeliveryType;
import com.example.food_delivery.domain.model.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class OrderCreateRequest {

    @NotNull
    private Long customerId;

    @NotNull
    private DeliveryType deliveryType;

    @NotNull
    private PaymentMethod paymentMethod;

    @Min(0)
    private int pointsToRedeem;

    @Valid
    @NotEmpty
    private List<OrderItemRequest> items = new ArrayList<>();

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public DeliveryType getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(DeliveryType deliveryType) {
        this.deliveryType = deliveryType;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public int getPointsToRedeem() {
        return pointsToRedeem;
    }

    public void setPointsToRedeem(int pointsToRedeem) {
        this.pointsToRedeem = pointsToRedeem;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }
}
