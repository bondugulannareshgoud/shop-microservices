package com.shop.order.service;

import com.shop.order.client.UserClient;
import com.shop.order.dto.OrderRequestDto;
import com.shop.order.dto.OrderResponseDto;
import com.shop.order.dto.ProductResponseDto;
import com.shop.order.dto.ProductStockUpdateRequest;
import com.shop.order.entity.OrderEntity;
import com.shop.order.entity.OrderStatus;
import com.shop.order.exception.OrderException;
import com.shop.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Contains the business logic for the Order Service.
 *
 * <p>This service coordinates information from User Service
 * and Product Service before creating an order.</p>
 *
 * <p>The Order Service does not directly access databases owned
 * by other services. Communication with User Service happens
 * through UserClient, while Product Service communication is
 * handled by ProductServiceClientService.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final ProductServiceClientService productServiceClientService;

    /**
     * Creates a new order.
     *
     * <p>The following operations are performed:</p>
     *
     * <ol>
     *     <li>Verify that the user exists.</li>
     *     <li>Retrieve product details.</li>
     *     <li>Calculate the total order amount.</li>
     *     <li>Build the order entity.</li>
     *     <li>Reduce product stock.</li>
     *     <li>Persist the order.</li>
     *     <li>Convert the entity into response DTO.</li>
     * </ol>
     *
     * @param request order creation request
     * @return created order response
     */
    /**
     * Performs the actual order creation process.
     *
     * @param request        order details
     * @param idempotencyKey unique request identifier
     * @return newly created order
     */
    public OrderResponseDto createOrder(OrderRequestDto request, String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key header cannot be empty");
        }

        return orderRepository.findByIdempotencyKey(idempotencyKey)
                .map(order -> {
                    log.info("Existing order found for key: {}", idempotencyKey);
                    return mapToResponse(order);
                })
                .orElseGet(() -> {
                    log.info("No existing order found. Creating new order.");
                    return createNewOrder(request, idempotencyKey);
                });
    }

    /**
     * Performs the actual order creation process.
     *
     * <p>The following operations are performed:</p>
     * <ol>
     *     <li>Verify that the user exists.</li>
     *     <li>Retrieve product details.</li>
     *     <li>Calculate the total order amount.</li>
     *     <li>Build the order entity.</li>
     *     <li>Reduce product stock.</li>
     *     <li>Persist the order.</li>
     *     <li>Convert the entity into response DTO.</li>
     * </ol>
     *
     * @param request        order details
     * @param idempotencyKey unique request identifier
     * @return newly created order response
     */
    public OrderResponseDto createNewOrder(OrderRequestDto request, String idempotencyKey) {

        // Step 1: Verify user exists
        userClient.getUserById(request.getUserId());

        // Step 2: Retrieve product details
        ProductResponseDto product =
                productServiceClientService.getProductById(
                        request.getProductId()
                );

        // Step 3: Calculate total amount
        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        // Step 4: Build order
        OrderEntity order = OrderEntity.builder()
                .userId(request.getUserId())
                .productId(product.getId())
                .quantity(request.getQuantity())
                .unitPrice(product.getPrice())
                .totalAmount(totalAmount)
                .status(OrderStatus.CREATED)
                .idempotencyKey(idempotencyKey)
                .build();

        ProductStockUpdateRequest stockRequest =
                ProductStockUpdateRequest.builder()
                        .quantity(request.getQuantity())
                        .build();

        // Step 5: Reduce stock
        productServiceClientService.reduceStock(
                product.getId(),
                stockRequest
        );

        try {
            // Step 6: Save order
            OrderEntity savedOrder = orderRepository.save(order);

            return mapToResponse(savedOrder);

        } catch (Exception exception) {

            // Restore stock if order saving fails
            try {
                productServiceClientService.restoreStock(
                        product.getId(),
                        stockRequest
                );
            } catch (Exception compensationException) {

                log.error(
                        "CRITICAL: Failed to restore stock for product: {}",
                        product.getId(),
                        compensationException
                );
            }

            throw exception;
        }
    }


    /**
     * Retrieves an order using its unique identifier.
     *
     * @param orderId order identifier
     * @return order response DTO
     * @throws OrderException if the order does not exist
     */
    public OrderResponseDto getOrderById(Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderException(
                                "Order not found with id: " + orderId
                        )
                );

        return mapToResponse(order);
    }

    /**
     * Retrieves all orders.
     *
     * @return list of order response DTOs
     */
    public List<OrderResponseDto> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all orders placed by a particular user.
     *
     * @param userId user identifier
     * @return list of orders belonging to the user
     */
    public List<OrderResponseDto> getOrdersByUserId(Long userId) {

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Converts an OrderEntity into OrderResponseDto.
     *
     * @param order order entity
     * @return order response DTO
     */
    private OrderResponseDto mapToResponse(OrderEntity order) {

        return OrderResponseDto.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .unitPrice(order.getUnitPrice())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .build();
    }
}