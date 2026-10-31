package com.shop.product.repository;

import com.shop.product.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for performing CRUD operations on ProductEntity.
 */
@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    /**
     * Reduces the stock of a product only when sufficient stock is available.
     *
     * <p>
     * The {@code stock >= quantity} condition prevents the stock
     * from becoming negative during concurrent order requests.
     * </p>
     *
     * @param productId product whose stock should be reduced
     * @param quantity quantity to reduce
     * @return number of rows updated; {@code 1} when successful,
     *         {@code 0} when the product does not exist or stock is insufficient
     */
    @Modifying
    @Query("""
            update ProductEntity p
            set p.stock = p.stock - :quantity
            where p.id = :productId
              and p.stock >= :quantity
            """)
    int reduceStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );
}