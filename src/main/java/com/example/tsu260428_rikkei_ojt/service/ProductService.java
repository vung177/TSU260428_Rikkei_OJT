package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.BadRequestException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ProductResponse;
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
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "productId","productName","unitPrice","stockQuantity","createdAt"
    );

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // Danh sách sản phẩm đang bán (có phân trang & sắp xếp)
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getUserProducts(int page, int size, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<ProductResponse> result = productRepository.findAllUserProducts(pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Xem chi tiết 1 sản phẩm đang bán theo ID
    @Transactional(readOnly = true)
    public ProductResponse getUserProductById(Long productId) {
        Product product = productRepository.findUserProductById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with this Id: " + productId));
        return ProductResponse.from(product);
    }

    // Tìm kiếm sản phẩm theo tên hoặc mô tả
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchProducts(String keyword, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductResponse> result = productRepository.searchUserProducts(safeKeyword, pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Lọc sản phẩm theo mã danh mục (chỉ lấy danh mục đang mở status = true)
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProductsByCategory(Long categoryId, int page, int size) {
        categoryRepository.findByCategoryIdAndStatusTrue(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with this Id: " + categoryId));
        Pageable pageable = PageRequest.of(Math.max(page, 0), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductResponse> result = productRepository.findUserProductsByCategoryId(categoryId, pageable).map(ProductResponse::from);
        return PageResponse.from(result);
    }

    // Danh sách sản phẩm nổi bật (isFeatured = true)
    @Transactional(readOnly = true)
    public List<ProductResponse> getFeaturedProducts(int limit) {
        return productRepository.findFeaturedProducts(PageRequest.of(0, normalizeLimit(limit))).stream().map(ProductResponse::from).toList();
    }

    // Danh sách sản phẩm mới nhất
    @Transactional(readOnly = true)
    public List<ProductResponse> getNewProducts(int limit) {
        return productRepository.findNewProducts(PageRequest.of(0, normalizeLimit(limit))).stream().map(ProductResponse::from).toList();
    }

    // Danh sách sản phẩm bán chạy nhất (tính trên các đơn hàng SUCCESS)
    @Transactional(readOnly = true)
    public List<ProductResponse> getBestSellerProducts(int limit) {
        return productRepository.findBestSellerProducts(
                OrderStatus.SUCCESS,
                PageRequest.of(0, normalizeLimit(limit))).stream().map(ProductResponse::from).toList();
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        String field = (sortBy == null || sortBy.isBlank()) ? "productId" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) throw new BadRequestException("Sort fields not allowed: " + field + ". Allowed: " + ALLOWED_SORT_FIELDS);
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page, 0), normalizeSize(size), Sort.by(sortDirection, field));
    }

    private int normalizeSize(int size) {
        if (size <= 0) return 10;
        return Math.min(size, 100);
    }

    private int normalizeLimit(int limit) {
        if (limit <= 0) return 10;
        return Math.min(limit, 100);
    }
}
