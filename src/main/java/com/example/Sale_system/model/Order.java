package com.example.Sale_system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(nullable = false)
    private String status = OrderStatus.Pending.name();
    @Column(nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();
    private LocalDateTime deliveryDate;
    private boolean completed;
    @Column(precision = 19, scale = 2)
    private BigDecimal totalPrice;
    private String paymentMethod;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    public String getStatusLabel() {
        try { return OrderStatus.from(status).label; }
        catch (IllegalArgumentException e) { return status; }
    }

    public List<OrderStatus> getTransitions() {
        try { return OrderStatus.from(status).next(); }
        catch (IllegalArgumentException e) { return List.of(); }
    }
}
