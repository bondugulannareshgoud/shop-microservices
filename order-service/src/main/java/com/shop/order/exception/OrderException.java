package com.shop.order.exception;

/**
 * Base runtime exception for business errors
 * occurring inside the Order Service.
 */
public class OrderException extends RuntimeException {

    /**
     * Creates an order exception with the given message.
     *
     * @param message error description
     */
    public OrderException(String message) {
        super(message);
    }
}