package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

// Dữ liệu đầu vào khi Admin thêm mới hoặc chỉnh sửa thông tin sản phẩm
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRequest {
    @NotBlank(message="Product name cannot be empty")
    @Size(max=100,message="Product name is about 100 characters")
    private String productName;

    private String description;

    @NotNull(message="Price cannot be empty")
    @DecimalMin(value="0.0",inclusive=true,message="The price have to be from 0")
    private BigDecimal unitPrice;

    @NotNull(message="Stock quantity cannot be empty")
    @Min(value=0,message="Stock quantity must be greater than or equal to 0")
    private Integer stockQuantity;

    @Size(max=255,message="Image URL can be at most 255 characters")
    private String image;

    @NotNull(message="Category Id is required")
    private Long categoryId;

    private Boolean isFeatured;



}
