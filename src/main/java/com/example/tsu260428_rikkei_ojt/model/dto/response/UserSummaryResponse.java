package com.example.tsu260428_rikkei_ojt.model.dto.response;


import com.example.tsu260428_rikkei_ojt.model.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

// Thông tin tài khoản người dùng trả về qua API (ẩn mật khẩu để đảm bảo bảo mật)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSummaryResponse {
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String avatar;
    private Boolean status;
    private List<String> roles;

    @JsonFormat(pattern="dd/MM/yyyy")
    private LocalDateTime createdAt;

    public static UserSummaryResponse from(User user){
        return UserSummaryResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullname())
                .phone(user.getPhone())
                .address(user.getAddress())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .roles(user.getRoles().stream().map(r -> r.getRoleName().name()).toList())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
