package com.example.Sale_system.repository;

import com.example.Sale_system.model.Cart;
import com.example.Sale_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
