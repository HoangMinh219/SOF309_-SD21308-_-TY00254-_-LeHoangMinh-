package com.polycoffee.service;

/** Gửi email. Lỗi gửi được báo bằng RuntimeException để Service có thể xử lý. */
public interface MailSender {
    void send(String to, String subject, String body);
}
