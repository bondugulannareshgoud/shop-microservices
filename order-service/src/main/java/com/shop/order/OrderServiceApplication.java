package com.shop.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point for the Order Service application.
 *
 * <p>{@link EnableFeignClients} enables OpenFeign so that
 * this service can communicate with other microservices
 * through declarative HTTP clients.</p>
 */
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

    /**
     * Starts the Order Service application.
     *
     * @param args application arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(
                OrderServiceApplication.class,
                args
        );
    }
}