package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ProductResponse;
import com.example.tsu260428_rikkei_ojt.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Các API tra cứu, tìm kiếm và xem chi tiết sản phẩm đang bán (mở tự do permitAll)
@RestController
@RequestMapping("/api.myservice.com/v1/products")
@RequiredArgsConstructor
public class UserProductController {
    private final ProductService productService;

    // Danh sách sản phẩm được bán (có phân trang và sắp xếp)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getUserProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getUserProducts(page, size, sortBy, direction)));
    }

    // Tìm kiếm sản phẩm theo tên
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> searchProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(productService.searchProducts(keyword, page, size)));
    }

    // Danh sách sản phẩm nổi bật
    @GetMapping("/featured-products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getFeaturedProducts(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getFeaturedProducts(limit)));
    }

    // Danh sách sản phẩm mới
    @GetMapping("/new-products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getNewProducts(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getNewProducts(limit)));
    }

    // Danh sách sản phẩm bán chạy
    @GetMapping("/best-seller-products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getBestSellerProducts(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getBestSellerProducts(limit)));
    }

    // Danh sách sản phẩm theo danh mục
    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProductsByCategory(categoryId, page, size)));
    }

    // Chi tiết thông tin sản phẩm theo id
    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getUserProductById(productId)));
    }
}
