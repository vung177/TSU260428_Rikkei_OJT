package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.BadRequestException;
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
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "categoryId", "categoryName", "status"
    );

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
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<CategoryResponse> result = categoryRepository.findAll(pageable)
                .map(CategoryResponse::from);
        return PageResponse.from(result);
    }

    // Xem chi tiết danh mục theo ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        Category category = findByIdOrThrow(categoryId);
        return CategoryResponse.from(category);
    }

    // Thêm mới danh mục
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.getCategoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category name already exists: " + name);
        }

        Category category = Category.builder().categoryName(name).description(request.getDescription()).status(request.getStatus() != null ? request.getStatus() : true).build();

        return CategoryResponse.from(categoryRepository.save(category));
    }

    // Cập nhật danh mục theo ID
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        Category category = findByIdOrThrow(categoryId);
        String name = request.getCategoryName().trim();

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
        Category category = findByIdOrThrow(categoryId);
        category.setStatus(false);
        categoryRepository.save(category);
    }

    private Category findByIdOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        String field = (sortBy == null || sortBy.isBlank()) ? "categoryId" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            throw new BadRequestException("Sort field not allowed: " + field + ". Allowed: " + ALLOWED_SORT_FIELDS);
        }
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(Math.max(page, 0), normalizeSize(size), Sort.by(sortDirection, field));
    }

    private int normalizeSize(int size) {
        if (size <= 0) return 10;
        return Math.min(size, 100);
    }
}
