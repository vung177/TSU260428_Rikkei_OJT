package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

// Giao tiếp DB cho bảng đơn đặt hàng (orders)
public interface OrderRepository extends JpaRepository<Order, Long>
{
}
