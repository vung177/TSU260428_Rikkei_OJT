package com.example.tsu260428_rikkei_ojt.model.dto.response;

import com.example.tsu260428_rikkei_ojt.model.entity.ShoppingCart;
import lombok.*;

import java.math.BigDecimal;

// Thông tin chi tiết 1 dòng sản phẩm trong giỏ hàng trả về cho người dùng
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItemResponse {
    private Long cartItemId;
    private Long productId;
    private String productName;
    private String image;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal lineTotal;
    private Integer stockQuantity;

    // Chuyển từ thực thể ShoppingCart sang DTO và tính thành tiền từng món (đơn giá * số lượng)
    public static CartItemResponse from(ShoppingCart cart) {
        BigDecimal price=cart.getProduct().getUnitPrice();
        BigDecimal total=price.multiply(BigDecimal.valueOf(cart.getOrderQuantity()));
        return CartItemResponse.builder()
                .cartItemId(cart.getShoppingCartId())
                .productId(cart.getProduct().getProductId())
                .productName(cart.getProduct().getProductName())
                .image(cart.getProduct().getImage())
                .unitPrice(price)
                .quantity(cart.getOrderQuantity())
                .lineTotal(total)
                .stockQuantity(cart.getProduct().getStockQuantity())
                .build();
    }
}
