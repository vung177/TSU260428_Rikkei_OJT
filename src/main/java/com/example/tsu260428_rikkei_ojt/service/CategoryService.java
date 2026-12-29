package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.DuplicateResourceException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.request.CategoryRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.CategoryResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.entity.Category;
import com.example.tsu260428_rikkei_ojt.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Xử lý nghiệp vụ bảng danh mục sản phẩm cho cả phía khách xem và Admin quản trị
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Danh sách danh mục đang hoạt động (status = true)
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findAllByStatusTrue().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    // Lấy tất cả danh mục, có phân trang và sắp xếp
    @Transactional(readOnly = true)
    public PageResponse<CategoryResponse> getCategories(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<CategoryResponse> result = categoryRepository.findAll(pageable)
                .map(CategoryResponse::from);
        return PageResponse.from(result);
    }

    // Xem chi tiết danh mục theo ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        return CategoryResponse.from(category);
    }

    // Thêm mới danh mục
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.getCategoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category name already exists: " + name);
        }

        Category category = Category.builder()
                .categoryName(name)
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : true)
                .build();

        return CategoryResponse.from(categoryRepository.save(category));
    }

    // Cập nhật danh mục theo ID
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        String name = request.getCategoryName().trim();
        // Kiểm tra trùng tên với các danh mục khác (loại trừ chính ID đang sửa)
        if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(name, categoryId)) {
            throw new DuplicateResourceException("Category name already exists: " + name);
        }

        category.setCategoryName(name);
        category.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            category.setStatus(request.getStatus());
        }

        return CategoryResponse.from(categoryRepository.save(category));
    }

    // Xóa mềm danh mục (status = false)
    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        category.setStatus(false);
        categoryRepository.save(category);
    }
}
