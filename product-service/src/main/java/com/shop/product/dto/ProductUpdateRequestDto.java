package com.shop.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

/**
 * Request DTO used when updating an existing product.
 *
 * <p>This DTO is intentionally separate from
 * {@link ProductRequestDto} so that create and update
 * operations can evolve independently.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateRequestDto {

    /**
     * Updated product name.
     */
    @NotBlank(message = "Product name is required")
    private String name;

    /**
     * Updated product description.
     */
    @NotBlank(message = "Product description is required")
    private String description;

    /**
     * Updated product price.
     */
    @NotNull(message = "Price is required")
    @DecimalMin(
            value = "0.01",
            message = "Price must be greater than 0"
    )
    private java.math.BigDecimal price;

    /**
     * Updated available stock.
     */
    @NotNull(message = "Stock is required")
    @PositiveOrZero(message = "Stock cannot be negative")
    private Integer stock;
}