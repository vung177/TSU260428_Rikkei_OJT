package com.example.tsu260428_rikkei_ojt.security;

import com.example.tsu260428_rikkei_ojt.model.entity.User;
import com.example.tsu260428_rikkei_ojt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Cầu nối tải thông tin User từ MySQL lên cho Spring Security khi đăng nhập hoặc kiểm tra token
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    // Tìm user theo username dưới DB (bỏ qua tài khoản đã xóa mềm) để nạp cho Spring Security
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .filter(u->!Boolean.TRUE.equals(u.getIsDeleted()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: "+username));
        return UserDetailsImpl.build(user);
    }
}
