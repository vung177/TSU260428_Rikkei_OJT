package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Giao tiếp DB cho bảng danh mục sản phẩm (categories)
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Lấy danh sách danh mục đang hoạt động (status = true)
    List<Category> findAllByStatusTrue();

    // Kiểm tra trùng tên danh mục không phân biệt hoa thường (lúc tạo mới và lúc sửa)
    boolean existsByCategoryNameIgnoreCase(String categoryName);
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(String categoryName, Long categoryId);
}
