package com.example.food_delivery.exception;

/**
 * Exceção lançada para operações de negócio inválidas
 */
public class BusinessException extends RuntimeException {
    
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}