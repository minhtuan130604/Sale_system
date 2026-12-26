package com.example.Sale_system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String status = "Chờ xác nhận";

    @Column(nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    private LocalDateTime deliveryDate;

    private boolean completed;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id") // để CartItem có cột order_id
    private List<CartItem> cartItems;

    private Double totalPrice;

    private String paymentMethod;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems; //= new ArrayList<>();



    public Order(User user, List<CartItem> cartItems) {
        this.user = user;
        this.cartItems = cartItems;
        this.orderDate = LocalDateTime.now();
        this.status = "Chờ xác nhận";
        this.completed = false;
    }


    public Order(User user, String status, LocalDateTime orderDate, LocalDateTime deliveryDate,
                 boolean completed, List<CartItem> cartItems, Double totalPrice, String paymentMethod) {
        this.user = user;
        this.status = status;
        this.orderDate = orderDate;
        this.deliveryDate = deliveryDate;
        this.completed = completed;
        this.cartItems = cartItems;
        this.totalPrice = totalPrice;
        this.paymentMethod = paymentMethod;
    }
}
