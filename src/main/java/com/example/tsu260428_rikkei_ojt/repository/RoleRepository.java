package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.Role;
import com.example.tsu260428_rikkei_ojt.model.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleName(RoleName roleName);
    boolean existsByRoleName(RoleName roleName);
}
