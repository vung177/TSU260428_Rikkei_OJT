package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

// Dữ liệu đầu vào khi người dùng đổi mật khẩu tài khoản cá nhân
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChangePasswordRequest {
    @NotBlank(message="Old password cannot be empty")
    private String oldPass;

    @NotBlank(message="New password cannot be empty")
    @Size(min=6,max=100,message="New password have to from 6 to 100 characters")
    private String newPass;

    @NotBlank(message="New password confirmation cannot be empty")
    private String confirmNewPass;
}
