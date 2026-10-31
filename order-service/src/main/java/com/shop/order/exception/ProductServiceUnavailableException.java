package com.shop.order.exception;

/**
 * Indicates that Product Service is temporarily unavailable.
 */
public class ProductServiceUnavailableException extends RuntimeException {

    public ProductServiceUnavailableException(String message) {
        super(message);
    }
}