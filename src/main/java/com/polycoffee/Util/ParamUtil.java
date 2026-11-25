package com.polycoffee.Util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.polycoffee.exception.ValidationException;

import jakarta.servlet.http.HttpServletRequest;

/** Lab 4 - Bài 1: đọc tham số request an toàn, không ném NumberFormatException. */
public final class ParamUtil {
    private ParamUtil() {}

    /** Chuỗi đã trim; thiếu tham số thì trả về defaultValue. */
    public static String getString(HttpServletRequest request, String name, String defaultValue) {
        String value = request.getParameter(name);
        return value == null ? defaultValue : value.trim();
    }

    public static int getInt(HttpServletRequest request, String name, int defaultValue) {
        try {
            return Integer.parseInt(getString(request, name, "").replace(",", ""));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static long getLong(HttpServletRequest request, String name, long defaultValue) {
        try {
            return Long.parseLong(getString(request, name, "").replace(",", ""));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double getDouble(HttpServletRequest request, String name, double defaultValue) {
        try {
            return Double.parseDouble(getString(request, name, "").replace(",", "."));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Hỗ trợ "true"/"on"/"1" (checkbox, select). */
    public static boolean getBoolean(HttpServletRequest request, String name, boolean defaultValue) {
        String value = getString(request, name, null);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return value.equalsIgnoreCase("true") || value.equalsIgnoreCase("on") || value.equals("1");
    }

    /** null nếu tham số trống hoặc không phải số; dùng cho bộ lọc tùy chọn. */
    public static Integer getIntOrNull(HttpServletRequest request, String name) {
        int value = getInt(request, name, Integer.MIN_VALUE);
        return value == Integer.MIN_VALUE ? null : value;
    }

    /** null nếu để trống; "true" / "false" thành Boolean. */
    public static Boolean getBooleanOrNull(HttpServletRequest request, String name) {
        String value = getString(request, name, "");
        if (value.isEmpty()) {
            return null;
        }
        return getBoolean(request, name, false);
    }

    /** Ngày dạng yyyy-MM-dd; trống thì trả về defaultValue, sai định dạng thì ném ValidationException. */
    public static LocalDate getDate(HttpServletRequest request, String name, LocalDate defaultValue) {
        String value = getString(request, name, "");
        if (value.isEmpty()) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Ngày không hợp lệ (định dạng yyyy-MM-dd): " + value);
        }
    }

    /** Ghép query string "a=1&b=2&" (bỏ giá trị trống) để giữ bộ lọc khi chuyển trang. */
    public static String buildQuery(String... keyValues) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            String value = keyValues[i + 1];
            if (value != null && !value.isEmpty()) {
                sb.append(keyValues[i]).append('=')
                  .append(URLEncoder.encode(value, StandardCharsets.UTF_8)).append('&');
            }
        }
        return sb.toString();
    }
}
