package com.shop.order.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * Represents product information received from
 * Product Service.
 *
 * <p>The price received from Product Service is used
 * by Order Service to calculate the order total.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDto {

    /**
     * Product ID.
     */
    private Long id;

    /**
     * Product name.
     */
    private String name;

    /**
     * Product description.
     */
    private String description;

    /**
     * Current product price.
     */
    private BigDecimal price;

    /**
     * Available stock.
     */
    private Integer stock;
}