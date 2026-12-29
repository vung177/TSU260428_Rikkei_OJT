package com.example.tsu260428_rikkei_ojt.model.dto.response;

import com.example.tsu260428_rikkei_ojt.model.entity.Order;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Thông tin tổng hợp của một đơn hàng kèm danh sách các món đã đặt
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponse {
    private Long orderId;
    private String serialNumber;
    private BigDecimal totalPrice;
    private String status;
    private String note;
    private String receiveName;
    private String receiveAddress;
    private String receivePhone;

    @JsonFormat(pattern="dd/MM/yyyy")
    private LocalDateTime createdAt;

    @JsonFormat(pattern="dd/MM/yyyy")
    private LocalDateTime receivedAt;

    private List<OrderDetailResponse>items;

    public static OrderResponse from(Order order) {
        List<OrderDetailResponse>details=order.getOrderDetails()==null ? List.of() : order.getOrderDetails().stream().map(OrderDetailResponse::from).toList();

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .serialNumber(order.getSerialNumber())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus().name())
                .note(order.getNote())
                .receiveName(order.getReceiveName())
                .receiveAddress(order.getReceiveAddress())
                .receivePhone(order.getReceivePhone())
                .createdAt(order.getCreatedAt())
                .receivedAt(order.getReceivedAt())
                .items(details)
                .build();
    }

}
