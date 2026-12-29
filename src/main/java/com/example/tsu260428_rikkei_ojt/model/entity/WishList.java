package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// Thực thể ánh xạ bảng wish_list (danh sách sản phẩm yêu thích của người dùng)
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(
        name = "wish_list",
        uniqueConstraints = @UniqueConstraint(name = "uq_wishlist_user_prod",columnNames = {"user_id","product_id"})
)
public class WishList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="wish_list_id")
    private Long wishListId;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private User user;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="product_id",nullable = false)
    private Product product;

    @CreationTimestamp
    @Column(name="created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;
}
