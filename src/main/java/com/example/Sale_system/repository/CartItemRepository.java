package com.example.Sale_system.repository;

import com.example.Sale_system.model.CartItem;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    @EntityGraph(attributePaths = "product")
    List<CartItem> findByCart_User_IdOrderById(Long userId);
    void deleteByCartIdAndProductId(Long cartId, Long productId);
}
