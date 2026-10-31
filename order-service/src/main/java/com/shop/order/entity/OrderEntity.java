package com.shop.order.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Represents an order stored in the Order Service database.
 *
 * <p>The Order Service owns this entity and its database.
 * It does not create JPA relationships directly with
 * User Service or Product Service because those belong
 * to separate microservices.</p>
 */
@Entity
@Table(
        name = "orders",
        indexes = {
                @Index(name = "idx_order_user_id", columnList = "user_id"),
                @Index(name = "idx_order_status", columnList = "status")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {

    /**
     * Unique identifier of the order.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID of the user who created the order.
     *
     * <p>This is intentionally stored as a simple Long.
     * We do NOT use {@code @ManyToOne} because the User
     * belongs to another microservice.</p>
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * ID of the product being ordered.
     *
     * <p>Like userId, this remains a simple ID because
     * Product Service owns the product data.</p>
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * Quantity of the product ordered.
     */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Price captured at the time the order was created.
     *
     * <p>We store the price in the order instead of relying
     * on the current product price because product prices
     * can change later.</p>
     */
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Total amount for this order.
     */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Current status of the order.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    /**
     * Version used for optimistic locking.
     *
     * <p>This prevents concurrent updates from silently
     * overwriting each other.</p>
     */
    @Version
    @Column(nullable = false)
    private Long version;

    /**
     * Unique identifier used to prevent duplicate order creation.
     */
    @Column(unique = true, nullable = false, updatable = false)
    private String idempotencyKey;
}