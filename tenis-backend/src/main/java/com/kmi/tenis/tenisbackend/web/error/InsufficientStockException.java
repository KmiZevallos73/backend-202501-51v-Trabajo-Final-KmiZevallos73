package com.kmi.tenis.tenisbackend.web.error;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) { super(message); }
}
