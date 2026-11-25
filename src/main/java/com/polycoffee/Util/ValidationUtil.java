package com.polycoffee.Util;

import java.util.regex.Pattern;

import com.polycoffee.exception.ValidationException;

/** Quy tắc validate dùng chung cho tầng Service (phía server của Y4). */
public final class ValidationUtil {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {}

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public static boolean isEmail(String s) {
        return s != null && s.length() <= 100 && EMAIL.matcher(s).matches();
    }

    /** Bắt buộc nhập, tối đa max ký tự; trả về chuỗi đã trim. */
    public static String requireText(String value, String label, int max) {
        if (isBlank(value)) {
            throw new ValidationException(label + " không được để trống");
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new ValidationException(label + " tối đa " + max + " ký tự");
        }
        return trimmed;
    }

    public static String requireEmail(String value) {
        if (isBlank(value)) {
            throw new ValidationException("Email không được để trống");
        }
        String trimmed = value.trim();
        if (!isEmail(trimmed)) {
            throw new ValidationException("Email không đúng định dạng");
        }
        return trimmed;
    }

    public static void requirePassword(String value, String label) {
        if (isBlank(value)) {
            throw new ValidationException(label + " không được để trống");
        }
        if (value.length() < 6 || value.length() > 50) {
            throw new ValidationException(label + " phải từ 6 đến 50 ký tự");
        }
    }
}
