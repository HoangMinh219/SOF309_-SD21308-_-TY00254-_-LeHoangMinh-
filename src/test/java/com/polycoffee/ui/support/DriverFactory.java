package com.polycoffee.ui.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Tạo và quản lý ChromeDriver theo luồng (ThreadLocal).
 * Selenium Manager (đi kèm selenium-java) tự tải chromedriver khớp với Chrome trên máy.
 */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    /** Khởi tạo Chrome theo cấu hình trong TestConfig (hiện cửa sổ hoặc headless). */
    public static WebDriver createChrome() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1366,900", "--remote-allow-origins=*", "--lang=vi");
        if (TestConfig.HEADLESS) {
            options.addArguments("--headless=new", "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        } else {
            options.addArguments("--start-maximized");
        }
        return new ChromeDriver(options);
    }

    /** Tạo và lưu ChromeDriver vào ThreadLocal để Test & Listener dùng chung. */
    public static WebDriver initDriver() {
        WebDriver driver = createChrome();
        DRIVER.set(driver);
        return driver;
    }

    /** Lấy ChromeDriver hiện tại của luồng (dùng bởi ScreenshotListener khi test fail). */
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    /** Đóng Chrome và giải phóng ThreadLocal. */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
