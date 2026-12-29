package com.example.tsu260428_rikkei_ojt.model.dto.response;

import com.example.tsu260428_rikkei_ojt.model.entity.OrderDetail;
import lombok.*;

import java.math.BigDecimal;

// Chi tiết từng sản phẩm bên trong một đơn hàng (sử dụng tên và đơn giá đã chốt lúc mua)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderDetailResponse {
    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer orderQuantity;
    private BigDecimal lineTotal;
    public static OrderDetailResponse from(OrderDetail detail){
        BigDecimal total=detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getOrderQuantity()));
                return OrderDetailResponse.builder()
                        .productId(detail.getProduct().getProductId())
                        .productName(detail.getName())
                        .unitPrice(detail.getUnitPrice())
                        .orderQuantity(detail.getOrderQuantity())
                        .lineTotal(total)
                        .build();
    }
}
