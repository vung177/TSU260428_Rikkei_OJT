package com.example.tsu260428_rikkei_ojt.config;

import com.example.tsu260428_rikkei_ojt.model.entity.Role;
import com.example.tsu260428_rikkei_ojt.model.entity.RoleName;
import com.example.tsu260428_rikkei_ojt.model.entity.User;
import com.example.tsu260428_rikkei_ojt.repository.RoleRepository;
import com.example.tsu260428_rikkei_ojt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

// Chạy tự động khi khởi động ứng dụng để tạo dữ liệu quyền và tài khoản Admin gốc
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Đưa mật khẩu ra biến môi trường
    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        // Tự động khởi tạo các quyền mặc định nếu bảng roles chưa có
        for(RoleName roleName: RoleName.values()){
            if(!roleRepository.existsByRoleName(roleName)){
                roleRepository.save(Role.builder().roleName(roleName).build());
                log.info("Seeded role: {}",roleName);
            }
        }
        // Tạo sẵn tài khoản quản trị mặc định admin01 ở lần chạy đầu tiên
        if(!userRepository.existsByUsername("admin01")){
            Role adminRole = roleRepository.findByRoleName(RoleName.ROLE_ADMIN)
                    .orElseThrow(()->new IllegalStateException("ROLE_ADMIN not found"));
            User admin = User.builder()
                    .username("admin01")
                    .email("admin@myservice.com")
                    .fullname("System Admin")
                    .password(passwordEncoder.encode(adminPassword))
                    .phone("09012345678")
                    .address("Tokyo, Japan")
                    .status(true)
                    .isDeleted(false)
                    .roles(Set.of(adminRole))
                    .build();

            userRepository.save(admin);
            log.info("Seeded default admin account: admin01");
        }

    }
}
