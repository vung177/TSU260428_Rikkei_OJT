package com.example.tsu260428_rikkei_ojt.exception;

// Ngoại lệ ném ra khi không tìm thấy bản ghi theo yêu cầu trong DB (trả mã 404)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {super(message);}
}
