package com.polycoffee.exception;

/** Dữ liệu hoặc nghiệp vụ không hợp lệ. Thông điệp tiếng Việt, hiển thị trực tiếp cho người dùng. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
