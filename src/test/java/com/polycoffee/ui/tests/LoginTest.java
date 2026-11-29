package com.polycoffee.ui.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.support.TestConfig;

/** Kịch bản UI cho chức năng Đăng nhập / Đăng xuất (dùng LoginPage). */
class LoginTest extends BaseTest {

    /** Quản lý nhập đúng email + mật khẩu thì được chuyển tới trang hóa đơn của quản lý và header hiện đúng tên. */
    @Test
    @DisplayName("UI_LOGIN_01: Đăng nhập quản lý thành công")
    void loginAsManager_redirectsToManagerBills() {
        LoginPage loginPage = new LoginPage(driver).open();

        // Nhập tài khoản quản lý và bấm Đăng nhập
        loginPage.login(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);
        loginPage.waitForUrlContains("/manager/bills");

        // Kiểm tra: URL đúng trang quản lý, header có tên người dùng và nút Đăng xuất
        assertTrue(loginPage.getCurrentUrl().endsWith("/manager/bills"));
        assertTrue(loginPage.isLoggedIn());
        assertTrue(loginPage.getHeaderUserText().contains(TestConfig.MANAGER_NAME));
    }

    /** Nhân viên đăng nhập đúng thì được chuyển tới trang phiếu bán hàng của nhân viên (không phải trang quản lý). */
    @Test
    @DisplayName("UI_LOGIN_02: Đăng nhập nhân viên thành công")
    void loginAsStaff_redirectsToStaffBills() {
        LoginPage loginPage = new LoginPage(driver).open();

        // Nhập tài khoản nhân viên và bấm Đăng nhập
        loginPage.login(TestConfig.STAFF_EMAIL, TestConfig.PASSWORD);
        loginPage.waitForUrlContains("/staff/bills");

        // Kiểm tra: vào đúng khu vực nhân viên và header hiện tên nhân viên
        assertTrue(loginPage.getCurrentUrl().endsWith("/staff/bills"));
        assertTrue(loginPage.getHeaderUserText().contains(TestConfig.STAFF_NAME));
    }

    /** Nhập sai mật khẩu thì vẫn ở trang đăng nhập, hiện lỗi từ server và giữ lại email đã nhập. */
    @Test
    @DisplayName("UI_LOGIN_03: Sai mật khẩu hiện thông báo lỗi")
    void loginWithWrongPassword_showsError() {
        LoginPage loginPage = new LoginPage(driver).open();

        // Đăng nhập với mật khẩu sai nhưng đúng định dạng (đủ 6 ký tự)
        loginPage.login(TestConfig.MANAGER_EMAIL, "sai-mat-khau");

        // Kiểm tra: có thông báo lỗi, chưa đăng nhập, email vẫn còn trong ô nhập
        assertEquals("Sai email hoặc mật khẩu", loginPage.getErrorMessage());
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isLoggedOut());
        assertEquals(TestConfig.MANAGER_EMAIL, loginPage.getEmailValue());
    }

    /** Để trống form: trình duyệt chặn gửi (thuộc tính required) nên không gửi request, vẫn ở trang đăng nhập. */
    @Test
    @DisplayName("UI_LOGIN_04: Để trống form bị chặn bởi validate HTML5")
    void loginWithEmptyForm_isBlockedByBrowser() {
        LoginPage loginPage = new LoginPage(driver).open();

        // Bấm Đăng nhập khi chưa nhập gì
        loginPage.submitEmpty();

        // Kiểm tra: ô email báo lỗi của trình duyệt, vẫn ở trang /login và form còn hiển thị
        assertFalse(loginPage.getEmailValidationMessage().isEmpty());
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isLoginFormDisplayed());
    }

    /** Email sai định dạng (thiếu @) bị trình duyệt chặn nhờ type="email". */
    @Test
    @DisplayName("UI_LOGIN_05: Email sai định dạng bị chặn")
    void loginWithInvalidEmailFormat_isBlockedByBrowser() {
        LoginPage loginPage = new LoginPage(driver).open();

        // Nhập email không có ký tự @ và mật khẩu hợp lệ
        loginPage.login("khong-phai-email", TestConfig.PASSWORD);

        // Kiểm tra: trình duyệt báo email không hợp lệ, không rời khỏi trang đăng nhập
        assertFalse(loginPage.getEmailValidationMessage().isEmpty());
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
    }

    /** Đăng xuất xong thì quay về trang đăng nhập và không còn vào được trang quản lý nữa. */
    @Test
    @DisplayName("UI_LOGIN_06: Đăng xuất và bị chặn truy cập trang quản lý")
    void logout_returnsToLoginAndBlocksManagerPages() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.loginAndWait(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);

        // Bấm Đăng xuất trên header
        loginPage.logout();

        // Kiểm tra: về trang đăng nhập, header không còn trạng thái đã đăng nhập
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isLoggedOut());

        // Thử vào thẳng trang quản lý khi chưa đăng nhập: bị chuyển lại về /login
        loginPage.goTo("/manager/categories");
        loginPage.waitForUrlContains("/login");
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
    }
}
