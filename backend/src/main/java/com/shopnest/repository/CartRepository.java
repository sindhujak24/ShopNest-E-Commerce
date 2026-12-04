package com.shopnest.repository;

import com.shopnest.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cart c where c.user.email = :email")
    Optional<Cart> lockByUserEmail(@Param("email") String email);

    Optional<Cart> findByUserId(Long userId);
}
