package com.polycoffee.exception;

/** Không đủ quyền với dữ liệu (ví dụ nhân viên xem hóa đơn của người khác). Controller trả về HTTP 403. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
