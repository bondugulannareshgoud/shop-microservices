package com.shop.order.repository;

import com.shop.order.entity.OrderEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsible for database operations
 * related to orders.
 *
 * <p>Spring Data JPA automatically provides CRUD
 * operations through {@link JpaRepository}.</p>
 */
@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    /**
     * Retrieves all orders placed by a specific user.
     *
     * @param userId user identifier
     * @return list of orders belonging to the user
     */
    List<OrderEntity> findByUserId(Long userId);

    /**
     * Finds an order using its idempotency key.
     *
     * @param idempotencyKey unique request identifier
     * @return matching order if already processed
     */
    Optional<OrderEntity> findByIdempotencyKey(String idempotencyKey);

    /**
     * Finds an order by its idempotency key while acquiring a database lock.
     *
     * @param idempotencyKey unique request identifier
     * @return matching order if present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrderEntity o WHERE o.idempotencyKey = :key")
    Optional<OrderEntity> findByIdempotencyKeyWithLock(
            @Param("key") String idempotencyKey);
}