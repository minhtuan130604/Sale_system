package com.example.Sale_system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quan hệ ManyToOne với Order
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    private Long productId;

    private String productName;

    private int quantity;

    @Column(precision = 19, scale = 2)
    private java.math.BigDecimal price;

    public OrderItem(Order order, Long productId, String productName, int quantity, java.math.BigDecimal price) {
        this.order = order;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    public java.math.BigDecimal getTotalPrice() {
        return price.multiply(java.math.BigDecimal.valueOf(quantity));
    }
}
