package com.example.tsu260428_rikkei_ojt.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

// Khung JSON trả về thống nhất cho mọi API (ẩn các trường mang giá trị null)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T>{
    private int status;
    private String message;
    private T data;
    private Object errors;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public static<T> ApiResponse<T> success(int status,String message,T data){
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static<T> ApiResponse<T> ok(T data){
        return success(200,"success",data);
    }

    public static<T> ApiResponse<T> error(int status,String message,Object errors){
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
