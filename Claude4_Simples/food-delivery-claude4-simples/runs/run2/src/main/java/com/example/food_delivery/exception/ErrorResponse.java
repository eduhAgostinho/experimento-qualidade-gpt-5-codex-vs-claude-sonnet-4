package com.example.food_delivery.exception;

import lombok.Data;

@Data
public class ErrorResponse {
    private String message;
    private String timestamp;
    private int status;
    private String path;
    
    public ErrorResponse(String message, int status, String path) {
        this.message = message;
        this.status = status;
        this.path = path;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }
}