package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

// Dữ liệu đầu vào khi người dùng thêm sản phẩm vào giỏ hàng
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AddToCartRequest {
    @NotNull(message="Product's Id cannot be empty")
    private Long productId;
    @NotNull(message="Quantity cannot be empty")
    @Min(value=1,message="Quantity have to be bigger than 0")
    private Integer quantity;
}
