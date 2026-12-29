package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Thực thể ánh xạ bảng orders (thông tin tổng quát của đơn đặt hàng)
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    @Column(name="serial_number", nullable = false,unique = true,length = 100)
    private String serialNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name="total_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalPrice;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable = false,length = 30)
    private OrderStatus status = OrderStatus.WAITING;

    @Column(name = "note",length = 100)
    private String note;

    @Column(name = "receive_name",nullable = false,length = 100)
    private String receiveName;

    @Column(name = "receive_address",nullable = false)
    private String receiveAddress;

    @Column(name = "receive_phone",nullable = false,length = 15)
    private String receivePhone;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    @Builder.Default
    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<OrderDetail> orderDetails = new ArrayList<>();

    // Tự động gán mã vận đơn UUID và ngày nhận hàng dự kiến (+4 ngày) nếu chưa có trước khi lưu
    @PrePersist
    public void prePersist() {
        if(this.serialNumber==null||this.serialNumber.isBlank()) this.serialNumber= UUID.randomUUID().toString();
        if(this.receivedAt==null) this.receivedAt= LocalDateTime.now().plusDays(4);
    }
}
