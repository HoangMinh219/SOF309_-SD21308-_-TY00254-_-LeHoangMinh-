package com.polycoffee.ui.tests;

import static org.testng.Assert.fail;

import java.net.HttpURLConnection;
import java.net.URI;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.support.DriverFactory;
import com.polycoffee.ui.support.TestConfig;

/**
 * Lớp cha TestNG cho mọi kịch bản Selenium UI: kiểm tra web đang chạy trước suite,
 * mở Chrome trước mỗi test và đóng sau mỗi test (quản lý qua DriverFactory ThreadLocal).
 */
public abstract class BaseTest {
    protected WebDriver driver;

    /** Kiểm tra web đang chạy; nếu chưa thì báo lỗi rõ ràng thay vì để Selenium báo lỗi khó hiểu. */
    @BeforeSuite(alwaysRun = true)
    public void checkWebIsRunning() {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(TestConfig.BASE_URL + "/login").toURL().openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(5000);
            int code = conn.getResponseCode();
            if (code != 200) {
                fail("Web trả về HTTP " + code + " tại " + TestConfig.BASE_URL + "/login. Hãy kiểm tra đã deploy đúng context path chưa "
                        + "(đổi bằng -Dbase.url=...).");
            }
        } catch (java.io.IOException e) {
            fail("Không kết nối được tới web tại " + TestConfig.BASE_URL + ". Hãy khởi động Tomcat/ứng dụng PolyCoffee trước "
                    + "(hoặc chỉ địa chỉ khác bằng -Dbase.url=...). Chi tiết: " + e.getMessage());
        }
    }

    /** Mở một cửa sổ Chrome mới (phiên đăng nhập sạch) trước mỗi test. */
    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        driver = DriverFactory.initDriver();
    }

    /** Đóng Chrome sau mỗi test, kể cả khi test lỗi (sau khi ScreenshotListener đã chụp ảnh). */
    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverFactory.quitDriver();
        driver = null;
    }

    /** Đăng nhập nhanh bằng tài khoản quản lý mẫu, dùng làm bước chuẩn bị cho các test cần quyền quản lý. */
    protected void loginAsManager() {
        new LoginPage(driver).open().loginAndWait(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);
    }
}
