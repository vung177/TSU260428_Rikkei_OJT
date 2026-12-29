package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.request.ProductRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ProductResponse;
import com.example.tsu260428_rikkei_ojt.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Các API quản lý sản phẩm dành cho quyền ROLE_ADMIN
@RestController
@RequestMapping("/api.myservice.com/v1/admin/products")
@RequiredArgsConstructor
public class AdminProductController {
    private final ProductService productService;

    // Danh sách tất cả sản phẩm chưa xóa mềm (phân trang và sắp xếp)
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(defaultValue = "productId")String sortBy,
            @RequestParam(defaultValue = "asc")String direction
    ){
        return ResponseEntity.ok(ApiResponse.ok(productService.getProducts(page,size,sortBy,direction)));
    }

    // Xem chi tiết sản phẩm theo ID
    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long productId){
        return ResponseEntity.ok(ApiResponse.ok(productService.getProductById(productId)));
    }

    // Thêm mới sản phẩm
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>>createProduct(@Valid @RequestBody ProductRequest request){
        ProductResponse created=productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201,"Create product successful",created));
    }

    // Cập nhật thông tin sản phẩm theo ID
    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>>updatedProduct(@PathVariable Long productId,@Valid @RequestBody ProductRequest request){
        return ResponseEntity.ok(ApiResponse.success(200,"Update product successful",productService.updateProduct(productId,request)));
    }

    // Xóa mềm sản phẩm (bật cờ isDeleted = true)
    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>>deleteProduct(@PathVariable Long productId){
        productService.deleteProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(200,"Deleted product successful",null));
    }

}
