package com.shop.product.exception;

/**
 * Thrown when a requested product does not exist.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}