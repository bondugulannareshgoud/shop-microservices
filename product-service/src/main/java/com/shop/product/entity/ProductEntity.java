package com.shop.product.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Represents a product stored in the database.
 *
 * <p>This class is a JPA entity and is mapped to the
 * {@code products} database table.</p>
 *
 * <p>The {@code version} field is used for optimistic locking.
 * It prevents one user from accidentally overwriting changes
 * made by another user at the same time.</p>
 */
@Entity
@Table(
        name = "products",
        indexes = {
                @Index(name = "idx_product_name", columnList = "name")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity {

    /**
     * Primary key of the product.
     *
     * <p>{@link GenerationType#IDENTITY} allows the database
     * to generate the ID.</p>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Product name.
     */
    @Column(nullable = false, length = 150)
    private String name;

    /**
     * Product description.
     */
    @Column(nullable = false, length = 500)
    private String description;

    /**
     * Product price.
     *
     * <p>BigDecimal is preferred over double for monetary
     * values because it provides precise decimal calculations.</p>
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /**
     * Number of products currently available.
     */
    @Column(nullable = false)
    private Integer stock;

    /**
     * Version number used by JPA for optimistic locking.
     *
     * <p>Whenever the entity is successfully updated,
     * JPA increments this value.</p>
     *
     * <p>If another transaction has already changed the
     * record, JPA detects the version mismatch and prevents
     * the stale update.</p>
     */
    @Version
    @Column(nullable = false)
    private Long version;
}