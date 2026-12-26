package com.example.Sale_system.repository;

import com.example.Sale_system.model.Order;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = "orderItems")
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    @EntityGraph(attributePaths = "orderItems")
    Optional<Order> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = "user")
    List<Order> findTop5ByOrderByOrderDateDesc();

    @EntityGraph(attributePaths = {"user", "orderItems"})
    List<Order> findAllByOrderByOrderDateDesc();

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = ?1")
    Optional<Order> lockById(Long id);

    @EntityGraph(attributePaths = "orderItems")
    @Query("""
        select o from Order o
        where o.status in ('Completed','Завершено','Đã nhận')
          and coalesce(o.deliveryDate, o.orderDate) >= ?1
          and coalesce(o.deliveryDate, o.orderDate) < ?2
        """)
    List<Order> completedSales(java.time.LocalDateTime start, java.time.LocalDateTime end);
}
