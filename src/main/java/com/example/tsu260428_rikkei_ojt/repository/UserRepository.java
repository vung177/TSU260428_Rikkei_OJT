package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Giao tiếp DB cho bảng người dùng (users): đăng nhập, kiểm tra trùng và tìm kiếm phân trang
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    // Kiểm tra trùng email/SĐT khi cập nhật hồ sơ (loại trừ chính userId đang sửa)
    boolean existsByEmailAndUserIdNot(String email, Long userId);
    boolean existsByPhoneAndUserIdNot(String phone, Long userId);

    // Lấy danh sách và tìm kiếm theo họ tên đối với các tài khoản chưa xóa mềm
    Page<User> findAllByIsDeletedFalse(Pageable pageable);
    Page<User> findAllByIsDeletedFalseAndFullnameContainingIgnoreCase(String keyword, Pageable pageable);
}

