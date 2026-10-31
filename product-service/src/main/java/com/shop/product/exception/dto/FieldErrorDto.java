package com.shop.product.exception.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an individual field validation error.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FieldErrorDto {

    private String field;
    private String message;
}