package com.polycoffee.ui.support;

/**
 * Cấu hình chung cho test UI. Mọi giá trị có thể ghi đè bằng tham số -D khi chạy Maven,
 * ví dụ: mvn test -Pui -Dbase.url=http://localhost:8080/polycoffee -Dheadless=true
 */
public final class TestConfig {
    /** Địa chỉ gốc của web đang chạy (gồm context path). */
    public static final String BASE_URL = trimSlash(System.getProperty("base.url", "http://localhost:8080/polycoffee"));
    /** true: chạy Chrome ẩn (tự bật khi chạy trên GitHub Actions CI=true); false: hiện cửa sổ Chrome. */
    public static final boolean HEADLESS = Boolean.parseBoolean(
            System.getProperty("headless", System.getenv("CI") != null ? "true" : "false"));
    /** Thời gian tối đa (giây) cho mỗi lần WebDriverWait. */
    public static final int WAIT_SECONDS = Integer.getInteger("wait.seconds", 10);

    /** Tài khoản mẫu trong database/polycoffee.sql (mật khẩu 123456). */
    public static final String MANAGER_EMAIL = "manager@polycoffee.com";
    public static final String MANAGER_NAME = "Nguyễn Quản Lý";
    public static final String STAFF_EMAIL = "staff1@polycoffee.com";
    public static final String STAFF_NAME = "Trần Văn Nhân";
    public static final String PASSWORD = "123456";

    private TestConfig() {}

    private static String trimSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
