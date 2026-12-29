package com.example.tsu260428_rikkei_ojt.exception;

// Ngoại lệ ném ra khi dữ liệu hoặc thao tác vi phạm quy tắc nghiệp vụ (trả mã 400)
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
