package com.shop.order.dto;

import lombok.*;

/**
 * Request DTO used by Order Service to request stock reduction
 * from Product Service.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockUpdateRequest {

    /**
     * Quantity of product stock to be reduced.
     */
    private Integer quantity;
}