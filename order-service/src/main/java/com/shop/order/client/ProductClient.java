package com.shop.order.client;

import com.shop.order.dto.ProductResponseDto;
import com.shop.order.dto.ProductStockUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign client used by Order Service to communicate
 * with Product Service.
 *
 * <p>The {@code product-service} name is resolved
 * through Eureka service discovery.</p>
 */
@FeignClient(name = "product-service")
public interface ProductClient {

    /**
     * Retrieves product details from Product Service.
     *
     * @param id product ID
     * @return product information
     */
    @GetMapping("/api/products/{id}")
    ProductResponseDto getProductById(
            @PathVariable("id") Long id
    );

    /**
     * Requests Product Service to reduce the available stock.
     *
     * @param id product ID
     * @param request stock reduction details
     */
    @PatchMapping("/api/products/{id}/stock")
    void reduceStock(
            @PathVariable("id") Long id,
            @RequestBody ProductStockUpdateRequest request
    );

    /**
     * Restores product stock.
     *
     * @param id product ID
     * @param request stock restoration request
     */
    @PatchMapping("/api/products/{id}/stock/restore")
    void restoreStock(
            @PathVariable("id") Long id,
            @RequestBody ProductStockUpdateRequest request
    );
}