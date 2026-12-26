package com.example.Sale_system.repository;

import com.example.Sale_system.model.Cart;
import com.example.Sale_system.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCartId(Long cartId);
    void deleteByCartIdAndProductId(Long cartId, Long productId);
    CartItem findByCartIdAndProductId(Long cartId, Long productId);


    void deleteByCartId(Long id);
}
