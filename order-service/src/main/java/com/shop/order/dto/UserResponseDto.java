package com.shop.order.dto;

import lombok.*;

/**
 * Represents the user information received from
 * User Service.
 *
 * <p>This DTO belongs to Order Service and is used only
 * for inter-service communication.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    /**
     * Unique user ID.
     */
    private Long id;

    /**
     * User name.
     */
    private String name;

    /**
     * User email address.
     */
    private String email;

    /**
     * User role.
     */
    private String role;
}