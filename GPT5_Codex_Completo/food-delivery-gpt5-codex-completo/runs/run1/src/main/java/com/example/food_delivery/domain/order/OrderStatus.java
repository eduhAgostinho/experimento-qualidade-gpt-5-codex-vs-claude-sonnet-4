package com.example.food_delivery.domain.order;

public enum OrderStatus {
    CRIADO,
    SAIU_PARA_ENTREGA,
    ENTREGUE;

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case CRIADO -> next == SAIU_PARA_ENTREGA;
            case SAIU_PARA_ENTREGA -> next == ENTREGUE;
            case ENTREGUE -> false;
        };
    }
}
