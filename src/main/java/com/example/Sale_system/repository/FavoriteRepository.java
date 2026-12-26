package com.example.Sale_system.repository;

import com.example.Sale_system.model.FavoriteItem;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface FavoriteRepository extends JpaRepository<FavoriteItem, Long> {
    @EntityGraph(attributePaths = "product")
    List<FavoriteItem> findByUserIdOrderByIdDesc(Long userId);
    void deleteByUserIdAndProductId(Long userId, Long productId);
    boolean existsByUserIdAndProductId(Long userId, Long productId);
}
