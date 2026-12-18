package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.BadRequestException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.response.CategoryResponse;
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
@Transactional(readOnly = true)
public class PublicCatalogService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "productId","productName","unitPrice","stockQuantity","createdAt"
    );

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<CategoryResponse> getActiveCategories(){
        return categoryRepository.findAllByStatusTrue().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    public PageResponse<ProductResponse> getPublicProducts(int page, int size, String sortBy, String direction){
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<ProductResponse> result = productRepository.findAllPublicProducts(pageable)
                .map(ProductResponse::from);
        return PageResponse.from(result);
    }

    public ProductResponse getPublicProductById(Long productId){
        Product product = productRepository.findPublicProductById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with this Id: " + productId));
        return ProductResponse.from(product);
    }

    public PageResponse<ProductResponse>searchProducts(String keyword,int page,int size){
        String safeKeyword = keyword == null ? "" : keyword.trim();
        Pageable pageable = PageRequest.of(Math.max(page,0), normalizeSize(size),Sort.by(Sort.Direction.DESC,"createdAt"));
        Page<ProductResponse>result=productRepository.searchPublicProducts(safeKeyword,pageable)
                .map(ProductResponse::from);
        return PageResponse.from(result);
    }

    public PageResponse<ProductResponse>getProductByCategory(Long categoryId,int page,int size){
        categoryRepository.findByCategoryIdAndStatusTrue(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with this Id: " + categoryId));

        Pageable pageable= PageRequest.of(Math.max(page,0),normalizeSize(size),Sort.by(Sort.Direction.DESC,"createdAt"));
        Page<ProductResponse> result = productRepository.findPublicProductsByCategoryId(categoryId, pageable)
                .map(ProductResponse::from);
        return PageResponse.from(result);
    }

    public List<ProductResponse> getFeatureProducts(int limit){
        return productRepository.findFeaturedProducts(PageRequest.of(0, normalizeLimit(limit))).stream()
                .map(ProductResponse::from)
                .toList();
    }

    public List<ProductResponse>getNewProducts(int limit){
        return productRepository.findNewProducts(PageRequest.of(0, normalizeLimit(limit))).stream()
                .map(ProductResponse::from)
                .toList();
    }

    public List<ProductResponse>getBestSellerProducts(int limit){
        return productRepository.findBestSellerProducts(OrderStatus.SUCCESS, PageRequest.of(0, normalizeLimit(limit))).stream()
                .map(ProductResponse::from)
                .toList();
    }

    private Pageable buildPageable(int page,int size,String sortBy,String direction){
        String field=(sortBy==null||sortBy.isBlank())?"productId":sortBy.trim();
        if(!ALLOWED_SORT_FIELDS.contains(field)){
            throw new BadRequestException("Sort fields not allowed: "+field+". Allowed: "+ALLOWED_SORT_FIELDS);
        }
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page,0),normalizeSize(size),Sort.by(sortDirection,field));
    }

    private int normalizeSize(int size){
        if(size<=0) return 10;
        return Math.min(size,100);
    }

    private int normalizeLimit(int limit){
        if(limit<=0) return 10;
        return Math.min(limit,100);
    }
}
