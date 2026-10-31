package com.shop.order.dto;

import com.shop.order.entity.OrderStatus;
import lombok.*;

import java.math.BigDecimal;

/**
 * Response DTO returned to the client after
 * an order operation.
 *
 * <p>The response contains the important information
 * about the created order without exposing the JPA entity.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {

    /**
     * Unique order ID.
     */
    private Long id;

    /**
     * User who placed the order.
     */
    private Long userId;

    /**
     * Product included in the order.
     */
    private Long productId;

    /**
     * Quantity ordered.
     */
    private Integer quantity;

    /**
     * Product price captured when the order was created.
     */
    private BigDecimal unitPrice;

    /**
     * Total amount for the order.
     */
    private BigDecimal totalAmount;

    /**
     * Current order status.
     */
    private OrderStatus status;
}