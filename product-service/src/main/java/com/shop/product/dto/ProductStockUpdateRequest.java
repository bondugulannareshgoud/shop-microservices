package com.shop.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * Request DTO used to reduce the available stock of a product.
 *
 * <p>
 * The quantity represents the number of units that should be
 * removed from the current product stock.
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockUpdateRequest {

    /**
     * Number of units to reduce from product stock.
     */
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than 0")
    private Integer quantity;
}