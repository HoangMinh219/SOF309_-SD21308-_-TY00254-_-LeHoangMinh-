package com.polycoffee.ui.tests;

import java.net.HttpURLConnection;
import java.net.URI;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.WebDriver;

import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.support.DriverFactory;
import com.polycoffee.ui.support.TestConfig;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * Lớp cha của mọi kịch bản Selenium: mở Chrome trước mỗi test, đóng sau mỗi test.
 * Gắn @Tag("ui") để `mvn test` (unit test) bỏ qua, chỉ chạy khi dùng `mvn test -Pui` hoặc bấm Run trong IDE.
 */
@Tag("ui")
abstract class BaseTest {
    protected WebDriver driver;

    /** Kiểm tra web đang chạy; nếu chưa thì báo lỗi rõ ràng thay vì để Selenium báo lỗi khó hiểu. */
    @BeforeAll
    static void checkWebIsRunning() {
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
    @BeforeEach
    void openBrowser() {
        driver = DriverFactory.createChrome();
    }

    /** Đóng Chrome sau mỗi test, kể cả khi test lỗi. */
    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Đăng nhập nhanh bằng tài khoản quản lý mẫu, dùng làm bước chuẩn bị cho các test cần quyền quản lý. */
    protected void loginAsManager() {
        new LoginPage(driver).open().loginAndWait(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);
    }
}
