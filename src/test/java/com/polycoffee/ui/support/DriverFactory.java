package com.polycoffee.ui.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Tạo ChromeDriver. Selenium Manager (đi kèm selenium-java) tự tải chromedriver khớp với Chrome trên máy. */
public final class DriverFactory {
    private DriverFactory() {}

    /** Khởi tạo Chrome theo cấu hình trong TestConfig (hiện cửa sổ hoặc headless). */
    public static WebDriver createChrome() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1366,900", "--remote-allow-origins=*", "--lang=vi");
        if (TestConfig.HEADLESS) {
            options.addArguments("--headless=new", "--disable-gpu");
        } else {
            options.addArguments("--start-maximized");
        }
        return new ChromeDriver(options);
    }
}
