package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

// Dữ liệu đầu vào khi người dùng tự cập nhật thông tin cá nhân (không cho sửa username và mật khẩu)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateAccountRequest {
    @NotBlank(message="Email cannot be empty")
    @Email(message="Email is not correct")
    @Size(max=255,message="Email have to more than 255 characters")
    private String email;

    @NotBlank(message="Your name cannot be empty")
    @Size(max=100,message="Your name have to more than 100 characters")
    private String fullname;

    @NotBlank(message="Your phone cannot be empty")
    @Pattern(regexp="^(0|\\+84)(3|5|7|8|9)[0-9]{8}$",message="Your number isnot correct")
    private String phone;

    @NotBlank(message="Your address cannot be empty")
    @Size(max=255,message="The address have to more than 255 characters")
    private String address;

    @Size(max=255,message="The Avatar URL have to be more than 255 character")
    private String avatar;
}
