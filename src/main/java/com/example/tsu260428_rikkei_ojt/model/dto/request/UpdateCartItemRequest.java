package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

// Dữ liệu đầu vào khi thay đổi số lượng đặt mua của 1 món hàng trong giỏ
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateCartItemRequest {
    @NotNull(message="Quantity cannot be empty")
    @Min(value=1,message="Quantity must be more than 0")
    private Integer quantity;
}
