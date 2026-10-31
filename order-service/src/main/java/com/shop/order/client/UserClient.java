package com.shop.order.client;

import com.shop.order.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client used by Order Service to communicate
 * with User Service.
 *
 * <p>The service name {@code user-service} is resolved
 * through Eureka instead of hardcoding an IP address
 * or port.</p>
 */
@FeignClient(name = "user-service")
public interface UserClient {

    /**
     * Retrieves a user by ID from User Service.
     *
     * @param id user ID
     * @return user information
     */
    @GetMapping("/api/users/{id}")
    UserResponseDto getUserById(
            @PathVariable("id") Long id
    );
}