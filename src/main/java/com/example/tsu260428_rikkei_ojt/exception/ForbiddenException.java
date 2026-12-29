package com.example.tsu260428_rikkei_ojt.exception;

// Ngoại lệ ném ra khi người dùng không đủ quyền thực hiện thao tác (trả mã 403)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
