package com.shop.user.repository;

import com.shop.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * Finds a user using the registered email address.
     *
     * @param email registered email address
     * @return matching user, if available
     */
    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}