package com.shop.product.service;

import com.shop.product.dto.ProductRequestDto;
import com.shop.product.dto.ProductResponseDto;
import com.shop.product.dto.ProductUpdateRequestDto;
import com.shop.product.entity.ProductEntity;
import com.shop.product.exception.ProductException;
import com.shop.product.exception.ProductNotFoundException;
import com.shop.product.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * Contains the business logic related to products.
 *
 * <p>The service layer sits between the controller and repository.
 * Controllers handle HTTP requests, while this class handles
 * application/business logic.</p>
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Creates and stores a new product.
     *
     * @param request product information received from the client
     * @return the newly created product as a response DTO
     */
    public ProductResponseDto createProduct(ProductRequestDto request) {

        ProductEntity product = ProductEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .build();

        ProductEntity savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    /**
     * Finds a product using its ID.
     *
     * @param id product ID
     * @return product information as a response DTO
     * @throws ProductNotFoundException when the product does not exist
     */
    public ProductResponseDto getProductById(Long id) {

        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id: " + id
                        )
                );

        return mapToResponse(product);
    }

    /**
     * Converts a ProductEntity into ProductResponseDto.
     *
     * <p>Entities should not be directly returned from REST APIs.
     * DTOs provide a clean boundary between the database model
     * and the API response.</p>
     */
    private ProductResponseDto mapToResponse(ProductEntity product) {

        return ProductResponseDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .build();
    }


    /**
     * Retrieves products using database-level pagination.
     *
     * <p>Pagination prevents the application from loading
     * all products into memory when the database contains
     * a large number of records.</p>
     *
     * @param pageable pagination and sorting information
     * @return paginated product response
     */
    public Page<ProductResponseDto> getProducts(Pageable pageable) {

        return productRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    /**
     * Updates an existing product.
     *
     * <p>The product is first retrieved from the database.
     * If it does not exist, {@link ProductNotFoundException}
     * is thrown.</p>
     *
     * @param id product ID
     * @param request updated product information
     * @return updated product response
     * @throws ProductNotFoundException when the product does not exist
     */
    public ProductResponseDto updateProduct(
            Long id,
            ProductUpdateRequestDto request
    ) {

        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id: " + id
                        )
                );

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

        ProductEntity updatedProduct =
                productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    /**
     * Deletes an existing product.
     *
     * @param id product ID
     * @throws ProductNotFoundException when the product does not exist
     */
    public void deleteProduct(Long id) {

        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id: " + id
                        )
                );

        productRepository.delete(product);
    }

    /**
     * Reduces the available stock for a product.
     *
     * <p>
     * This operation is transactional so the stock update is completed
     * atomically.
     * </p>
     *
     * @param productId product ID
     * @param quantity quantity to reduce
     * @throws ProductException when the product does not exist
     *                          or there is insufficient stock
     */
    @Transactional
    public void reduceStock(Long productId, Integer quantity) {

        int updatedRows = productRepository.reduceStock(productId, quantity);

        if (updatedRows == 0) {
            throw new ProductException(
                    "Insufficient stock or product not found: " + productId
            );
        }
    }

    /**
     * Restores the available stock for a product.
     *
     * <p>This operation is used as a compensation action when
     * an order operation fails after stock has already been reduced.</p>
     *
     * @param productId product ID
     * @param quantity quantity to restore
     * @throws ProductNotFoundException when the product does not exist
     */
    @Transactional
    public void restoreStock(Long productId, Integer quantity) {

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id: " + productId
                        )
                );

        product.setStock(product.getStock() + quantity);

        productRepository.save(product);
    }
}