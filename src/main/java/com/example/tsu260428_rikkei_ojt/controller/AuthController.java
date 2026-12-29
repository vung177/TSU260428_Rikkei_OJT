package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.request.SignInRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.SignUpRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.AuthResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.UserSummaryResponse;
import com.example.tsu260428_rikkei_ojt.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Các API đăng ký và đăng nhập tài khoản (mở tự do permitAll)
@RestController
@RequestMapping("/api.myservice.com/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    // Đăng ký tài khoản khách hàng mới
    @PostMapping("/sign-up")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> signUp(@Valid @RequestBody SignUpRequest request) {
        UserSummaryResponse data = authService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201,"Account registed succeesfully", data));
    }

    // Đăng nhập và nhận chuỗi JWT accessToken
    @PostMapping("/sign-in")
    public ResponseEntity<ApiResponse<AuthResponse>> signIn(@Valid @RequestBody SignInRequest request) {
        AuthResponse data = authService.signIn(request);
        return ResponseEntity.ok(ApiResponse.success(200,"Login successfully",data));
    }
}
