package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Test;

import com.polycoffee.ui.pages.LoginPage;

/**
 * Kịch bản cố ý FAIL để minh họa tính năng tự động chụp ảnh màn hình của ScreenshotListener
 * khi chạy suite testng-demo-fail.xml.
 */
public class ScreenshotDemoTest extends BaseTest {

    @Test(description = "UI_DEMO_FAIL: Ca cố ý thất bại để minh họa ScreenshotListener chụp ảnh vào screenshots/")
    public void intentionallyFailingCheck() {
        LoginPage loginPage = new LoginPage(driver).open();
        assertEquals(loginPage.getCurrentUrl(), "https://expected-mismatch-for-screenshot-demo.invalid",
                "Cố ý tạo lỗi để kiểm chứng ScreenshotListener chụp ảnh màn hình");
    }
}
