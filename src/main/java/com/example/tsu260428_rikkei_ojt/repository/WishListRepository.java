package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.WishList;
import org.springframework.data.jpa.repository.JpaRepository;

// Giao tiếp DB cho bảng danh sách sản phẩm yêu thích (wish_list)
public interface WishListRepository extends JpaRepository<WishList, Long> {
}
