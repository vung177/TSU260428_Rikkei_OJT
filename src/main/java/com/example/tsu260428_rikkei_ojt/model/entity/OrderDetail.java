package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

// Thực thể ánh xạ bảng order_details (lưu từng món hàng và đơn giá tại thời điểm đặt đơn)
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "order_details")
public class OrderDetail {
    // Khóa chính gồm cặp (order_id, product_id)
    @EmbeddedId
    private OrderDetailId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("orderId")
    @JoinColumn(name = "order_id",nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId")
    @JoinColumn(name = "product_id",nullable = false)
    private Product product;

    @Column(name = "name",nullable = false,length = 100)
    private String name;

    @Column(name = "unit_price",nullable = false,precision = 15,scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "order_quantity",nullable = false)
    private Integer orderQuantity;
}
