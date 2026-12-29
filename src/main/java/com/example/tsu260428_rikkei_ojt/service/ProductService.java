package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.DuplicateResourceException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.request.ProductRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ProductResponse;
import com.example.tsu260428_rikkei_ojt.model.entity.Category;
import com.example.tsu260428_rikkei_ojt.model.entity.OrderStatus;
import com.example.tsu260428_rikkei_ojt.model.entity.Product;
import com.example.tsu260428_rikkei_ojt.repository.CategoryRepository;
import com.example.tsu260428_rikkei_ojt.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Xử lý nghiệp vụ bảng sản phẩm cho cả phía khách hàng tra cứu và Admin quản trị
@Service
@RequiredArgsConstructor
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // Danh sách sản phẩm đang bán (có phân trang & sắp xếp)
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getUserProducts(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<ProductResponse> result = productRepository.findAllUserProducts(pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Xem chi tiết 1 sản phẩm đang bán theo ID (chưa xóa mềm và danh mục đang mở)
    @Transactional(readOnly = true)
    public ProductResponse getUserProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()) && Boolean.TRUE.equals(p.getCategory().getStatus()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with this Id: " + productId));
        return ProductResponse.from(product);
    }

    // Tìm kiếm sản phẩm theo tên hoặc mô tả
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(String keyword, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductResponse> result = productRepository.searchUserProducts(safeKeyword, pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Lọc sản phẩm theo mã danh mục (chỉ lấy danh mục đang mở status = true)
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProductsByCategory(Long categoryId, int page, int size) {
        categoryRepository.findById(categoryId)
                .filter(c -> Boolean.TRUE.equals(c.getStatus()))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with this Id: " + categoryId));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductResponse> result = productRepository.findUserProductsByCategoryId(categoryId, pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Danh sách sản phẩm nổi bật (isFeatured = true)
    @Transactional(readOnly = true)
    public List<ProductResponse> getFeaturedProducts(int limit) {
        return productRepository.findFeaturedProducts(PageRequest.of(0, limit)).stream().map(ProductResponse::from).toList();
    }

    // Danh sách sản phẩm mới nhất
    @Transactional(readOnly = true)
    public List<ProductResponse> getNewProducts(int limit) {
        return productRepository.findNewProducts(PageRequest.of(0, limit)).stream().map(ProductResponse::from).toList();
    }

    // Danh sách sản phẩm bán chạy nhất (tính trên các đơn hàng SUCCESS)
    @Transactional(readOnly = true)
    public List<ProductResponse> getBestSellerProducts(int limit) {
        return productRepository.findBestSellerProducts(OrderStatus.SUCCESS, PageRequest.of(0, limit))
                .stream().map(ProductResponse::from).toList();
    }

    // Danh sách sản phẩm phía Admin (phân trang & sắp xếp)
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<ProductResponse> result = productRepository.findAllAdminProducts(pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Chi tiết sản phẩm phía Admin theo ID
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with this Id: " + productId));
        return ProductResponse.from(product);
    }

    // Thêm mới sản phẩm
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String name = request.getProductName().trim();
        if (productRepository.existsByProductNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Product name already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with this Id: " + request.getCategoryId()));

        Product product = Product.builder()
                // Tự sinh mã SKU duy nhất bằng UUID
                .sku(UUID.randomUUID().toString())
                .productName(name)
                .description(request.getDescription())
                .unitPrice(request.getUnitPrice())
                .stockQuantity(request.getStockQuantity())
                .image(request.getImage())
                .category(category)
                .isFeatured(Boolean.TRUE.equals(request.getIsFeatured()))
                .isDeleted(false)
                .build();
        return ProductResponse.from(productRepository.save(product));
    }

    // Cập nhật sản phẩm theo ID
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest request) {
        Product product = productRepository.findById(productId)
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with this Id: " + productId));

        String name = request.getProductName().trim();
        if (productRepository.existsByProductNameIgnoreCaseAndProductIdNot(name, productId)) {
            throw new DuplicateResourceException("Product name already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with this Id: " + request.getCategoryId()));

        product.setProductName(name);
        product.setDescription(request.getDescription());
        product.setUnitPrice(request.getUnitPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImage(request.getImage());
        product.setCategory(category);
        if (request.getIsFeatured() != null) {
            product.setIsFeatured(request.getIsFeatured());
        }
        return ProductResponse.from(productRepository.save(product));
    }

    // Xóa mềm sản phẩm (isDeleted = true)
    @Transactional
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with this Id: " + productId));
        product.setIsDeleted(true);
        productRepository.save(product);
    }
}
