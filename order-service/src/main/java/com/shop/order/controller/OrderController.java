package com.shop.order.controller;

import com.shop.order.dto.OrderRequestDto;
import com.shop.order.dto.OrderResponseDto;
import com.shop.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller responsible for Order Service APIs.
 *
 * <p>The controller handles HTTP requests and delegates
 * business operations to {@link OrderService}.</p>
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Creates a new order.
     *
     * <p>The {@link Valid} annotation triggers validation
     * rules defined in {@link OrderRequestDto}.</p>
     *
     * @param request order creation request
     * @return created order with HTTP 201 status
     */
//    @PostMapping
//    public ResponseEntity<OrderResponseDto> createOrder(
//            @Valid @RequestBody OrderRequestDto request
//    ) {
//        System.out.println("Inside the ordercontroller ");
//        OrderResponseDto response =
//                orderService.createOrder(request);
//
//        return ResponseEntity
//                .status(HttpStatus.CREATED)
//                .body(response);
//    }

    /**
     * Creates an order using an idempotency key.
     *
     * @param idempotencyKey unique key to prevent duplicate orders
     * @param request order creation details
     * @return created or previously existing order
     */
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody OrderRequestDto request) {

        log.info("Creating order with idempotency key: {}", idempotencyKey);

        OrderResponseDto response =
                orderService.createOrder(request, idempotencyKey);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param id order identifier
     * @return requested order
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrder(
            @PathVariable("id") Long id) {

        log.info("Fetching order with id: {}", id);

        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    /**
     * Retrieves all orders.
     *
     * @return list of all orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {

        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * Retrieves all orders placed by a specific user.
     *
     * @param userId user identifier
     * @return user's orders
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDto>> getOrdersByUserId(
            @PathVariable("userId") Long userId) {

        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }
}