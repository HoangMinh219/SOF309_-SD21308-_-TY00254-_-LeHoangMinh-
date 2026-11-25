package com.polycoffee.exception;

/** Không tìm thấy bản ghi theo id. Controller trả về HTTP 404. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
