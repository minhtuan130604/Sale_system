package com.example.Sale_system.model;

import jakarta.persistence.*;
import lombok.*;

@Getter @NoArgsConstructor
@Entity
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class FavoriteItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    public FavoriteItem(Long userId, Product product) {
        this.userId = userId;
        this.product = product;
    }
}
