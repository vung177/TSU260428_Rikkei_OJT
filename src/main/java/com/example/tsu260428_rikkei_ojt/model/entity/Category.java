package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.*;
import lombok.*;

// Thực thể ánh xạ bảng categories (danh mục phân loại sản phẩm)
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name",nullable = false,unique = true)
    private String categoryName;

    @Column(name = "description",columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    @Column(name = "status",nullable = false)
    private Boolean status = true;
}
