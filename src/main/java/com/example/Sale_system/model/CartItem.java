package com.example.Sale_system.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;  // Liên kết với Cart

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;  // Liên kết với Product

    @ManyToOne // ✅ Liên kết với Order
    @JoinColumn(name = "order_id") // ✅ Khớp với cột trong database
    private Order order;

    @Column(nullable = false)
    private int quantity;

    // Constructor mặc định
    public CartItem() {}

    // Constructor với Cart và Product
    public CartItem(Cart cart, Product product, int quantity) {
        this.cart = cart;
        this.product = product;
        this.quantity = quantity;
    }

    public String getProductName() {
        return (product != null) ? product.getName() : "Tên sản phẩm không có";
    }


    // Phương thức tính tổng giá trị của sản phẩm trong giỏ hàng
    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }
}
