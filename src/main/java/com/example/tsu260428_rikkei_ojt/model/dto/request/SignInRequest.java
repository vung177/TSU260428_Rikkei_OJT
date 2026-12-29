package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

// Dữ liệu đầu vào khi người dùng gửi yêu cầu đăng nhập
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SignInRequest {
    @NotBlank(message="Username cannot be empty")
    private String username;
    @NotBlank(message="Password cannot be empty")
    private String password;
}
