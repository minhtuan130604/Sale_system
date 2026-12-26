package com.example.Sale_system.repository;

import com.example.Sale_system.model.Order;
import com.example.Sale_system.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE MONTH(o.orderDate) = MONTH(CURRENT_DATE)")
    Double calculateRevenueForCurrentMonth();

    @EntityGraph(attributePaths = "orderItems")
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId")
    List<Order> findByUserId(Long userId);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderItems WHERE o.user.id = :userId ORDER BY o.orderDate DESC")
    List<Order> findByUserWithItems(@Param("userId") Long userId);

    @Query("SELECT o FROM Order o JOIN FETCH o.user")
    List<Order> findAllWithUser();

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.orderItems")
    List<Order> findAllWithOrderItems();


    @Query("SELECT FUNCTION('YEAR', o.orderDate) AS year, FUNCTION('MONTH', o.orderDate) AS month, SUM(o.totalPrice) AS revenue " +
            "FROM Order o GROUP BY FUNCTION('YEAR', o.orderDate), FUNCTION('MONTH', o.orderDate) ORDER BY year, month")
    List<Object[]> findMonthlyRevenue();

    @Query("SELECT FUNCTION('YEAR', o.orderDate) AS year, FUNCTION('WEEK', o.orderDate) AS week, SUM(o.totalPrice) AS revenue " +
            "FROM Order o GROUP BY FUNCTION('YEAR', o.orderDate), FUNCTION('WEEK', o.orderDate) ORDER BY year, week")
    List<Object[]> findWeeklyRevenue();



}


