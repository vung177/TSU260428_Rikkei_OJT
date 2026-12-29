package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.*;
import lombok.*;

// Thực thể ánh xạ bảng shopping_cart (mỗi cặp user_id và product_id là duy nhất trong giỏ)
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(
        name="shopping_cart",
        uniqueConstraints=@UniqueConstraint(name="uq_cart_user_prod",columnNames={"user_id","product_id"})
)
public class ShoppingCart {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="shopping_cart_id")
    private Long shoppingCartId;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private User user;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="product_id",nullable = false)
    private Product product;

    @Column(name="order_quantity",nullable = false)
    private Integer orderQuantity;
}
