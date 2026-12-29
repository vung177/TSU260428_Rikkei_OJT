package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.OrderDetail;
import com.example.tsu260428_rikkei_ojt.model.entity.OrderDetailId;
import org.springframework.data.jpa.repository.JpaRepository;

// Giao tiếp DB cho bảng chi tiết đơn hàng (order_details) sử dụng khóa phức hợp OrderDetailId
public interface OrderDetailRepository extends JpaRepository<OrderDetail, OrderDetailId>
{
}
