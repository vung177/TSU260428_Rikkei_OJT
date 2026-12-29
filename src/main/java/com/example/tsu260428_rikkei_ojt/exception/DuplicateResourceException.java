package com.example.tsu260428_rikkei_ojt.exception;

// Ngoại lệ ném ra khi dữ liệu bị trùng lặp với bản ghi đã có trong DB (trả mã 409)
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
