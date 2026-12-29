package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.DuplicateResourceException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.request.SignInRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.SignUpRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.AuthResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.UserSummaryResponse;
import com.example.tsu260428_rikkei_ojt.model.entity.Role;
import com.example.tsu260428_rikkei_ojt.model.entity.RoleName;
import com.example.tsu260428_rikkei_ojt.model.entity.User;
import com.example.tsu260428_rikkei_ojt.repository.RoleRepository;
import com.example.tsu260428_rikkei_ojt.repository.UserRepository;
import com.example.tsu260428_rikkei_ojt.security.JwtProvider;
import com.example.tsu260428_rikkei_ojt.security.UserDetailsImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

// Xử lý nghiệp vụ đăng ký tài khoản mới và xác thực đăng nhập cấp JWT
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    // Đăng ký tài khoản mới và gán quyền mặc định ROLE_USER
    @Transactional
    public UserSummaryResponse signUp(SignUpRequest request) {
        // Kiểm tra trùng username, email và số điện thoại trước khi tạo
        if(userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username is already in use: "+request.getUsername());
        }
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already in use: "+request.getEmail());
        }
        if(userRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone is already in use: "+request.getPhone());
        }

        Role userRole = roleRepository.findByRoleName(RoleName.ROLE_USER)
                .orElseThrow(()->new ResourceNotFoundException("Cannot find role: "+RoleName.ROLE_USER));

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim())
                .fullname(request.getFullname().trim())
                // Mã hóa mật khẩu bằng BCrypt trước khi lưu xuống DB
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .avatar(request.getAvatar())
                .status(true)
                .isDeleted(false)
                .roles(Set.of(userRole))
                .build();

        User saved = userRepository.save(user);
        return UserSummaryResponse.from(saved);
    }

    // Xác thực đăng nhập và cấp JWT token cho người dùng
    public AuthResponse signIn(SignInRequest request){
        // Nhờ Spring Security kiểm tra username, mật khẩu và trạng thái khóa tài khoản
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String token = jwtProvider.generateToken(userDetails);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(userDetails.getUserId())
                .username(userDetails.getUsername())
                .fullname((userDetails.getFullname()))
                .email(userDetails.getEmail())
                .roles(roles)
                .build();
    }
}
