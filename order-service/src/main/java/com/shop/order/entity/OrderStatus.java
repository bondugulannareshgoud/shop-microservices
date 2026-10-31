package com.shop.order.entity;

/**
 * Represents the lifecycle status of an order.
 *
 * <p>Keeping order status as an enum prevents invalid
 * status values from being stored in the database.</p>
 */
public enum OrderStatus {

    /**
     * Order has been created but processing has not started.
     */
    CREATED,

    /**
     * Order is currently being processed.
     */
    PROCESSING,

    /**
     * Order has been successfully confirmed.
     */
    CONFIRMED,

    /**
     * Order has been cancelled.
     */
    CANCELLED,

    PENDING
}