package com.shop.product.controller;

import com.shop.product.dto.ProductRequestDto;
import com.shop.product.dto.ProductResponseDto;
import com.shop.product.dto.ProductStockUpdateRequest;
import com.shop.product.dto.ProductUpdateRequestDto;
import com.shop.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller responsible for product APIs.
 *
 * <p>The controller handles HTTP requests and delegates
 * business operations to {@link ProductService}.</p>
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * Creates a new product.
     *
     * @param request product details received from the client
     * @return created product with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<ProductResponseDto> createProduct(
            @Valid @RequestBody ProductRequestDto request
    ) {

        ProductResponseDto response =
                productService.createProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Retrieves a product using its ID.
     *
     * @param id product ID
     * @return product details with HTTP 200 status
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProduct(
            @PathVariable("id") Long id
    ) {

        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }

    /**
     * Retrieves products using pagination and sorting.
     *
     * <p>Example:</p>
     * <pre>
     * GET /api/products?page=0&size=10
     * </pre>
     *
     * <p>Default page size is 10 and products are sorted
     * by ID in ascending order.</p>
     *
     * @param pageable pagination and sorting information
     * @return paginated product list with HTTP 200 status
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponseDto>> getProducts(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {

        return ResponseEntity.ok(
                productService.getProducts(pageable)
        );
    }

    /**
     * Updates an existing product.
     *
     * <p>The request body is validated using {@link Valid}.
     * The product ID comes from the URL path.</p>
     *
     * @param id      product ID
     * @param request updated product information
     * @return updated product with HTTP 200 status
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductUpdateRequestDto request
    ) {

        ProductResponseDto response =
                productService.updateProduct(id, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Deletes an existing product.
     *
     * @param id product ID
     * @return HTTP 204 when deletion is successful
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable("id") Long id
    ) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Reduces the available stock for a product.
     *
     * <p>
     * This endpoint is called by the Order Service when an order
     * is being created.
     * </p>
     *
     * @param id product ID
     * @param request stock reduction request
     * @return HTTP 204 when stock is successfully reduced
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> reduceStock(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductStockUpdateRequest request
    ) {

        productService.reduceStock(id, request.getQuantity());

        return ResponseEntity.noContent().build();
    }

    /**
     * Restores product stock.
     *
     * <p>This endpoint is used by the Order Service when stock was
     * reduced successfully but a later order operation failed.</p>
     *
     * @param id product ID
     * @param request stock restoration request
     * @return HTTP 204 when stock is successfully restored
     */
    @PatchMapping("/{id}/stock/restore")
    public ResponseEntity<Void> restoreStock(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductStockUpdateRequest request
    ) {

        productService.restoreStock(
                id,
                request.getQuantity()
        );

        return ResponseEntity.noContent().build();
    }
}