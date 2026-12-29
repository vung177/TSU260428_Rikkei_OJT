package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

// Dữ liệu đầu vào và các điều kiện kiểm tra khi đăng ký tài khoản mới
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SignUpRequest {
    @NotBlank(message="Username cannot be empty")
    @Size(min=6,max=100,message="Username must be between 6 to 100 characters")
    // Chỉ cho phép chữ cái và chữ số viết liền, không chứa dấu cách hay ký tự đặc biệt
    @Pattern(regexp = "^[a-zA-Z0-9]+$",message="Username cannot contains special characters or spaces")
    private String username;

    @NotBlank(message="Email is required")
    @Email(message="Please enter a valid email address.")
    @Size(max=255,message="Email cannot exceed 255 characters")
    private String email;

    @NotBlank(message = "Full name is required")
    @Size(max=100,message="Full name cannot exceed 100 characters")
    private String fullname;

    @NotBlank(message="Password is required")
    @Size(min=6,max=100,message="Password must be between 6 to 100 characters")
    private String password;

    @NotBlank(message="Phone number is required")
    @Pattern(regexp = "^(0|\\+84)(3|5|7|8|9)[0-9]{8}$",message="Invalid phone number")
    private String phone;

    @NotBlank(message="Address is required")
    @Size(max=255,message="Address cannot exceed 255 characters")
    private String address;

    @Size(max=255,message="Avatar URL cannot exceed 255 characters")
    private String avatar;
}
