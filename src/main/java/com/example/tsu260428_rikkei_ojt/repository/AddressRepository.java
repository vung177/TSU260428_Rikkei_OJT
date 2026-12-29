package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

// Giao tiếp DB cho bảng sổ địa chỉ nhận hàng (addresses)
public interface AddressRepository extends JpaRepository<Address, Long> {
}
