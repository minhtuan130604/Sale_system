package com.example.Sale_system.service;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orders;

    @Transactional
    public void updateOrderStatus(Long id, OrderStatus next) {
        Order order = orders.lockById(id).orElseThrow();
        if (!order.getTransitions().contains(next)) throw new IllegalArgumentException("Статус изменился");
        order.setStatus(next.name());
        order.setCompleted(next == OrderStatus.Completed);
        if (order.isCompleted()) order.setDeliveryDate(LocalDateTime.now());
    }

    public record Report(BigDecimal revenue, int count, long units, List<ProductSalesDTO> top) {}

    public Report report(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        List<Order> sales = orders.completedSales(start, start.plusMonths(1));
        BigDecimal revenue = sales.stream().map(Order::getTotalPrice).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var byProduct = sales.stream().flatMap(o -> o.getOrderItems().stream())
                .collect(Collectors.groupingBy(OrderItem::getProductName, Collectors.summingInt(OrderItem::getQuantity)));
        long units = byProduct.values().stream().mapToLong(Integer::longValue).sum();
        var top = byProduct.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5).map(e -> new ProductSalesDTO(e.getKey(), e.getValue())).toList();
        return new Report(revenue, sales.size(), units, top);
    }
}
