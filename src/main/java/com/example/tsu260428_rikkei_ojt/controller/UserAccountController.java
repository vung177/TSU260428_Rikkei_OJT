package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.request.ChangePasswordRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.UpdateAccountRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.UserSummaryResponse;
import com.example.tsu260428_rikkei_ojt.security.UserDetailsImpl;
import com.example.tsu260428_rikkei_ojt.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// Các API xem, cập nhật thông tin cá nhân và đổi mật khẩu của người dùng đang đăng nhập
@RestController
@RequestMapping("/api.myservice.com/v1/user/account")
@RequiredArgsConstructor
public class UserAccountController {
    private final UserService userService;
    // Xem thông tin tài khoản của người dùng đang đăng nhập
    @GetMapping
    public ResponseEntity<ApiResponse<UserSummaryResponse>>getAccount(@AuthenticationPrincipal UserDetailsImpl currentUser){
        return ResponseEntity.ok(ApiResponse.ok(userService.getAccount(currentUser.getUserId())));
    }
    // Cập nhật thông tin hồ sơ cá nhân
    @PutMapping
    public ResponseEntity<ApiResponse<UserSummaryResponse>>updateAccount(@AuthenticationPrincipal UserDetailsImpl currentUser, @Valid @RequestBody UpdateAccountRequest request){
        UserSummaryResponse updated=userService.updateAccount(currentUser.getUserId(),request);
        return ResponseEntity.ok(ApiResponse.success(200,"User's information successfully updated",updated));
    }
    // Đổi mật khẩu tài khoản đang đăng nhập
    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>>changePassword(@AuthenticationPrincipal UserDetailsImpl currentUser, @Valid @RequestBody ChangePasswordRequest request){
        userService.changePassword(currentUser.getUserId(),request);
        return ResponseEntity.ok(ApiResponse.success(200,"User's password successfully changed",null));
    }
}
