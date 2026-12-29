package com.example.tsu260428_rikkei_ojt.advice;

import com.example.tsu260428_rikkei_ojt.exception.BadRequestException;
import com.example.tsu260428_rikkei_ojt.exception.DuplicateResourceException;
import com.example.tsu260428_rikkei_ojt.exception.ForbiddenException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// Trạm bắt lỗi tập trung cho toàn bộ các Controller để trả về chung định dạng JSON ApiResponse
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    // Bắt lỗi dữ liệu đầu vào không hợp lệ khi kiểm tra @Valid trên các Request DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex){
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for(FieldError error:ex.getBindingResult().getFieldErrors()){
            fieldErrors.put(error.getField(),error.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(400,"Input is invalid",fieldErrors));
    }

    // Bắt lỗi không tìm thấy dữ liệu theo ID (404)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(404, ex.getMessage(),null));
    }

    // Bắt lỗi trùng lặp dữ liệu đã tồn tại như username, email, tên danh mục/sản phẩm (409)
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicate(DuplicateResourceException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(409,ex.getMessage(),null));
    }

    // Bắt các lỗi vi phạm quy tắc nghiệp vụ (400)
    @ExceptionHandler({BadRequestException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(RuntimeException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(400,ex.getMessage(),null));
    }

    // Bắt lỗi đăng nhập sai tài khoản hoặc mật khẩu (401)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(401,"Id or Password incorrect",null));
    }

    // Bắt lỗi tài khoản đang bị khóa hoặc đã xóa mềm (403)
    @ExceptionHandler({DisabledException.class, LockedException.class})
    public ResponseEntity<ApiResponse<Void>> handleAccountLocked(RuntimeException ex){
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(403,"Account was locked or disabled",null));
    }

    // Bắt lỗi không đủ quyền truy cập tài nguyên (403)
    @ExceptionHandler({ForbiddenException.class, AccessDeniedException.class})
    public ResponseEntity<ApiResponse<Void>> handleForbidden(RuntimeException ex){
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(403,ex.getMessage(),null));
    }

    // Bắt các lỗi hệ thống phát sinh ngoài dự kiến, chỉ ghi log nội bộ và ẩn chi tiết với người dùng (500)
    @ExceptionHandler({Exception.class})
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex){
        log.error("Unexpected error", ex); // Ghi vào log nhật ký
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(500,"Something went wrong, please try again later",null));
    }
}
