package com.example.tsu260428_rikkei_ojt.model.dto.response;

import lombok.*;

import java.util.List;

// Dữ liệu trả về sau khi đăng nhập thành công (gồm JWT accessToken và thông tin tài khoản)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private String accessToken;

    @Builder.Default
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String fullname;
    private String email;
    private List<String> roles;
}
