package com.example.food_delivery.domain.enums;

/**
 * Enum representing kitchen job status
 */
public enum KitchenJobStatus {
    NA_FILA("In queue"),
    EM_PREPARO("In preparation"),
    PRONTO("Ready");

    private final String description;

    KitchenJobStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}