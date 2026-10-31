package com.shop.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * Request DTO used to create a new order.
 *
 * <p>This class represents data received from the client.
 * It is intentionally separate from {@code OrderEntity}
 * so that the database model is not directly exposed
 * through the REST API.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDto {

    /**
     * ID of the user placing the order.
     */
    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be greater than 0")
    private Long userId;

    /**
     * ID of the product being ordered.
     */
    @NotNull(message = "Product ID is required")
    @Positive(message = "Product ID must be greater than 0")
    private Long productId;

    /**
     * Number of units being ordered.
     */
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;
}