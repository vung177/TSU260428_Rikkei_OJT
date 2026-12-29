package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.CategoryResponse;
import com.example.tsu260428_rikkei_ojt.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api.myservice.com/v1/categories")
@RequiredArgsConstructor
public class UserCategoryController {
    private final CategoryService categoryService;

    // Danh sách các danh mục đang mở bán (status = true)
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getActiveCategories() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getActiveCategories()));
    }
}
