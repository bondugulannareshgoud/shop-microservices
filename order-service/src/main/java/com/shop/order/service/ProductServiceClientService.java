package com.shop.order.service;

import com.shop.order.client.ProductClient;
import com.shop.order.dto.ProductResponseDto;
import com.shop.order.dto.ProductStockUpdateRequest;
import com.shop.order.exception.ProductServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Handles communication between Order Service and Product Service.
 *
 * <p>This class isolates external Product Service communication
 * from the core order business logic.</p>
 *
 * <p>Resilience mechanisms such as Retry and Circuit Breaker
 * are applied to Product Service calls.</p>
 */
@Service
@RequiredArgsConstructor
public class ProductServiceClientService {

    private final ProductClient productClient;

    /**
     * Retrieves product details from Product Service.
     *
     * <p>If the Product Service temporarily fails, Retry attempts
     * the request according to the configured retry policy.
     * If the failures continue, the Circuit Breaker invokes the
     * fallback method.</p>
     *
     * @param productId product identifier
     * @return product details
     */
    @Retry(name = "productService")
    @CircuitBreaker(
            name = "productService",
            fallbackMethod = "productServiceFallback"
    )
    public ProductResponseDto getProductById(Long productId) {

        return productClient.getProductById(productId);
    }


    /**
     * Reduces product stock in Product Service.
     *
     * @param productId product identifier
     * @param request   stock reduction request
     */
    @Retry(name = "productService")
    @CircuitBreaker(
            name = "productService",
            fallbackMethod = "productStockFallback"
    )
    public void reduceStock(
            Long productId,
            ProductStockUpdateRequest request) {

        productClient.reduceStock(productId, request);
    }

    /**
     * Restores product stock as a compensation action.
     *
     * <p>This method is called when stock was already reduced
     * but a subsequent order operation failed.</p>
     *
     * @param productId product ID
     * @param request stock restoration request
     */
    public void restoreStock(
            Long productId,
            ProductStockUpdateRequest request) {

        productClient.restoreStock(productId, request);
    }


    /**
     * Fallback for product retrieval failures.
     *
     * @param productId product identifier
     * @param throwable original exception
     * @return never returns normally
     */
//    private ProductResponseDto productServiceFallback(
//            Long productId,
//            Throwable throwable) {
//
//        throw new ProductServiceUnavailableException(
//                "Product Service is temporarily unavailable. Please try again later."
//        );
//    }

    private ProductResponseDto productServiceFallback(
            Long productId,
            Throwable throwable) {

        System.err.println("========== PRODUCT GET FALLBACK ==========");
        System.err.println("Product ID: " + productId);
        System.err.println("Exception Type: " + throwable.getClass().getName());
        System.err.println("Message: " + throwable.getMessage());

        throwable.printStackTrace();

        throw new ProductServiceUnavailableException(
                "Product Service is temporarily unavailable. Please try again later."
        );
    }


    /**
     * Fallback for stock reduction failures.
     *
     * @param productId product identifier
     * @param request   stock reduction request
     * @param throwable original exception
     */
//    private void productStockFallback(
//            Long productId,
//            ProductStockUpdateRequest request,
//            Throwable throwable) {
//
//        throw new ProductServiceUnavailableException(
//                "Product Service is temporarily unavailable. Please try again later."
//        );
//    }

    private void productStockFallback(
            Long productId,
            ProductStockUpdateRequest request,
            Throwable throwable) {

        // Business error from Product Service.
        // Do not convert it into 503.
        if (throwable instanceof feign.FeignException.BadRequest) {
            throw (feign.FeignException.BadRequest) throwable;
        }

        // Technical failure → Service Unavailable
        throw new ProductServiceUnavailableException(
                "Product Service is temporarily unavailable. Please try again later."
        );
    }
}