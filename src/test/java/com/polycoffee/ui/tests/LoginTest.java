package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.support.TestConfig;

/** Kịch bản TestNG + Selenium UI cho chức năng Đăng nhập / Đăng xuất (dùng LoginPage). */
public class LoginTest extends BaseTest {

    /** Quản lý nhập đúng email + mật khẩu thì được chuyển tới trang hóa đơn của quản lý và header hiện đúng tên. */
    @Test(groups = "smoke", description = "UI_LOGIN_01: Đăng nhập quản lý thành công")
    public void loginAsManager_redirectsToManagerBills() {
        LoginPage loginPage = new LoginPage(driver).open();

        loginPage.login(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);
        loginPage.waitForUrlContains("/manager/bills");

        assertTrue(loginPage.getCurrentUrl().endsWith("/manager/bills"));
        assertTrue(loginPage.isLoggedIn());
        assertTrue(loginPage.getHeaderUserText().contains(TestConfig.MANAGER_NAME));
    }

    /** Nhân viên đăng nhập đúng thì được chuyển tới trang phiếu bán hàng của nhân viên. */
    @Test(groups = "smoke", description = "UI_LOGIN_02: Đăng nhập nhân viên thành công")
    public void loginAsStaff_redirectsToStaffBills() {
        LoginPage loginPage = new LoginPage(driver).open();

        loginPage.login(TestConfig.STAFF_EMAIL, TestConfig.PASSWORD);
        loginPage.waitForUrlContains("/staff/bills");

        assertTrue(loginPage.getCurrentUrl().endsWith("/staff/bills"));
        assertTrue(loginPage.getHeaderUserText().contains(TestConfig.STAFF_NAME));
    }

    /** DataProvider kiểm thử đăng nhập hàng loạt nhiều tài khoản (Data-Driven). */
    @DataProvider(name = "loginAccounts")
    public Object[][] loginAccounts() {
        return new Object[][] {
            {TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD, true, "/manager/bills", TestConfig.MANAGER_NAME},
            {TestConfig.STAFF_EMAIL, TestConfig.PASSWORD, true, "/staff/bills", TestConfig.STAFF_NAME},
            {TestConfig.MANAGER_EMAIL, "sai-mat-khau", false, "/login", "Sai email hoặc mật khẩu"},
            {"nobody@polycoffee.com", TestConfig.PASSWORD, false, "/login", "Sai email hoặc mật khẩu"},
        };
    }

    @Test(groups = "smoke", dataProvider = "loginAccounts",
            description = "UI_LOGIN_DP: Đăng nhập hàng loạt tài khoản bằng @DataProvider")
    public void loginDataDriven(String email, String password, boolean expectSuccess,
            String expectedUrlSuffix, String expectedText) {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login(email, password);

        if (expectSuccess) {
            loginPage.waitForUrlContains(expectedUrlSuffix);
            assertTrue(loginPage.getCurrentUrl().endsWith(expectedUrlSuffix));
            assertTrue(loginPage.getHeaderUserText().contains(expectedText));
        } else {
            assertEquals(loginPage.getErrorMessage(), expectedText);
            assertTrue(loginPage.getCurrentUrl().endsWith(expectedUrlSuffix));
            assertTrue(loginPage.isLoggedOut());
        }
    }

    /** Nhập sai mật khẩu thì vẫn ở trang đăng nhập, hiện lỗi từ server và giữ lại email đã nhập. */
    @Test(groups = "regression", description = "UI_LOGIN_03: Sai mật khẩu hiện thông báo lỗi")
    public void loginWithWrongPassword_showsError() {
        LoginPage loginPage = new LoginPage(driver).open();

        loginPage.login(TestConfig.MANAGER_EMAIL, "sai-mat-khau");

        assertEquals(loginPage.getErrorMessage(), "Sai email hoặc mật khẩu");
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isLoggedOut());
        assertEquals(loginPage.getEmailValue(), TestConfig.MANAGER_EMAIL);
    }

    /** Để trống form: trình duyệt chặn gửi (thuộc tính required) nên không gửi request. */
    @Test(groups = "regression", description = "UI_LOGIN_04: Để trống form bị chặn bởi validate HTML5")
    public void loginWithEmptyForm_isBlockedByBrowser() {
        LoginPage loginPage = new LoginPage(driver).open();

        loginPage.submitEmpty();

        assertFalse(loginPage.getEmailValidationMessage().isEmpty());
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isLoginFormDisplayed());
    }

    /** Email sai định dạng (thiếu @) bị trình duyệt chặn nhờ type="email". */
    @Test(groups = "regression", description = "UI_LOGIN_05: Email sai định dạng bị chặn")
    public void loginWithInvalidEmailFormat_isBlockedByBrowser() {
        LoginPage loginPage = new LoginPage(driver).open();

        loginPage.login("khong-phai-email", TestConfig.PASSWORD);

        assertFalse(loginPage.getEmailValidationMessage().isEmpty());
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
    }

    /** Đăng xuất xong thì quay về trang đăng nhập và không còn vào được trang quản lý nữa. */
    @Test(groups = "regression", description = "UI_LOGIN_06: Đăng xuất và bị chặn truy cập trang quản lý")
    public void logout_returnsToLoginAndBlocksManagerPages() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.loginAndWait(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);

        loginPage.logout();

        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
        assertTrue(loginPage.isLoggedOut());

        loginPage.goTo("/manager/categories");
        loginPage.waitForUrlContains("/login");
        assertTrue(loginPage.getCurrentUrl().endsWith("/login"));
    }
}
