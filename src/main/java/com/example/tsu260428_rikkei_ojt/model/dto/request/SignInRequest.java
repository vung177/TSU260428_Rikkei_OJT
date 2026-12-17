package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignInRequest {
    @NotBlank(message="Username cannot be empty")
    private String username;
    @NotBlank(message="Password cannot be empty")
    private String password;
}
