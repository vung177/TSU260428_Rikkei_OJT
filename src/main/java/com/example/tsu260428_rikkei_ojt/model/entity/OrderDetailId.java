package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

// Khóa chính phức hợp gồm cặp (orderId, productId) dùng cho bảng order_details
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class OrderDetailId implements Serializable {
    @Column(name="order_id")
    private Long orderId;

    @Column(name="product_id")
    private Long productId;
}
