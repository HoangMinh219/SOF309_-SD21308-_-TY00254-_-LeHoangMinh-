package com.polycoffee.exception;

/** Dữ liệu bị trùng (tên loại đồ uống, email nhân viên...). */
public class DuplicateException extends ValidationException {
    public DuplicateException(String message) {
        super(message);
    }
}
