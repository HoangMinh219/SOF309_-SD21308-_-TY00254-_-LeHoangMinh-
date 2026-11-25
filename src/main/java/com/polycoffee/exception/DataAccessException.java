package com.polycoffee.exception;

/** Lỗi SQL được bọc lại để DAO không bắt buộc khai báo SQLException. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
