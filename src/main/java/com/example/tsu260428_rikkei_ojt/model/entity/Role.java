package com.example.tsu260428_rikkei_ojt.model.entity;

import jakarta.persistence.*;
import lombok.*;

// Thực thể ánh xạ bảng roles (lưu các quyền hạn trong hệ thống như ROLE_ADMIN, ROLE_USER)
@Entity
@Table(name="roles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="role_id")
    private Long roleId;

    @Enumerated(EnumType.STRING)
    @Column(name="role_name",nullable = false,unique = true)
    private RoleName roleName;
}
