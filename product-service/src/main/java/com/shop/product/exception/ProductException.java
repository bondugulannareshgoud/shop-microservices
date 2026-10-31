package com.shop.product.exception;

/**
 * Custom runtime exception used for product-related business errors.
 *
 * <p>
 * This exception is thrown when a product operation cannot be completed
 * because of a business rule violation, such as insufficient stock.
 * </p>
 */
public class ProductException extends RuntimeException {

    /**
     * Creates a new ProductException with the specified error message.
     *
     * @param message description of the product-related error
     */
    public ProductException(String message) {
        super(message);
    }
}