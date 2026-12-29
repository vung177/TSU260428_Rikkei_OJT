package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

// Dữ liệu đầu vào khi Admin tạo mới hoặc cập nhật danh mục
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CategoryRequest {
    @NotBlank(message="Category name cannot be blank")
    @Size(max=100,message="Category name is max 100 character")
    private String categoryName;
    private String description;
    private Boolean status;
}
