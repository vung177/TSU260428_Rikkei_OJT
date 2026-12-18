package com.example.tsu260428_rikkei_ojt.model.dto.response;

import com.example.tsu260428_rikkei_ojt.model.entity.Category;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse {
    private Long categoryId;
    private String categoryName;
    private String description;
    private Boolean status;

    public static CategoryResponse from(Category category){
        return CategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getCategoryName())
                .description(category.getDescription())
                .status(category.getStatus())
                .build();
    }
}
