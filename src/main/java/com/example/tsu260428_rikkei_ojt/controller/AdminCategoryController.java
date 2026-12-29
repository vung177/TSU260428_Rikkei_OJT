package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.request.CategoryRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.CategoryResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Các API quản lý danh mục sản phẩm dành cho quyền ROLE_ADMIN
@RestController
@RequestMapping("/api.myservice.com/v1/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final CategoryService categoryService;

    // Danh sách tất cả danh mục (có phân trang và sắp xếp)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CategoryResponse>>> getAllCategories(
            @RequestParam(defaultValue="0")int page,
            @RequestParam(defaultValue="10")int size,
            @RequestParam(defaultValue="categoryId")String sortBy,
            @RequestParam(defaultValue="asc")String direction){
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getCategories(page,size,sortBy,direction))   );

    }
    // Xem chi tiết danh mục theo ID
    @GetMapping("/{categoryId}")
    public ResponseEntity<ApiResponse<CategoryResponse>>getCategoryById(@PathVariable Long categoryId){
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getCategoryById(categoryId)));
    }
    // Thêm mới danh mục
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request){
        CategoryResponse created=categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201,"Category created successfully",created));
    }

    // Cập nhật thông tin danh mục
    @PutMapping("/{categoryId}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(@PathVariable Long categoryId, @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(200,"Category updated successfully",categoryService.updateCategory(categoryId,request)));
    }

    // Xóa mềm danh mục (chuyển status về false)
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long categoryId){
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(200,"Category deleted successfully",null));
    }

}
