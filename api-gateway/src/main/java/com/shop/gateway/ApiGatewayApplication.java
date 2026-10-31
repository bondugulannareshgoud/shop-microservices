package com.shop.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the API Gateway application.
 *
 * <p>
 * The API Gateway acts as a single entry point for client requests
 * and routes them to the appropriate microservices.
 * </p>
 */
@SpringBootApplication
public class ApiGatewayApplication {

    /**
     * Starts the API Gateway application.
     *
     * @param args application startup arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}

//The flow is:
//        1. Request reaches API Gateway.
//        2. Gateway checks the Path predicate.
//        3. It identifies the product-service route.
//        4. Gateway asks Eureka for the product-service instance.
//        5. LoadBalancer selects an instance.
//        6. Request reaches Product Service.
//        7. Product Service returns the response through Gateway.