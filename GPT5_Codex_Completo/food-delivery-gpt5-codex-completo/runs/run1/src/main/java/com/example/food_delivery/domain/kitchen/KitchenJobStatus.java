package com.example.food_delivery.domain.kitchen;

public enum KitchenJobStatus {
    NA_FILA,
    EM_PREPARO,
    PRONTO;

    public boolean canTransitionTo(KitchenJobStatus next) {
        return switch (this) {
            case NA_FILA -> next == EM_PREPARO || next == PRONTO;
            case EM_PREPARO -> next == PRONTO;
            case PRONTO -> false;
        };
    }
}
