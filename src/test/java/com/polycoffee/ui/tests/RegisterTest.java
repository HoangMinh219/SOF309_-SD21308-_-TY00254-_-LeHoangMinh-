package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.pages.RegisterPage;
import com.polycoffee.ui.pages.StaffListPage;
import com.polycoffee.ui.support.TestConfig;

/**
 * Kịch bản TestNG + Selenium UI cho thêm tài khoản nhân viên mới (RegisterPage + StaffListPage).
 * Dữ liệu tạo ra có email duy nhất theo thời gian và được xóa sau mỗi test nên không làm bẩn database.
 */
public class RegisterTest extends BaseTest {
    private String createdEmail;

    /** Sau mỗi test: nếu có tạo nhân viên thì đăng nhập quản lý và xóa đi để database trở về như cũ. */
    @AfterMethod(alwaysRun = true)
    public void cleanUpCreatedStaff() {
        if (createdEmail == null || driver == null) {
            return;
        }
        try {
            driver.manage().deleteAllCookies();
            loginAsManager();
            StaffListPage list = new StaffListPage(driver).open().searchByEmail(createdEmail);
            if (list.isStaffListed(createdEmail)) {
                list.deleteStaff(createdEmail);
            }
        } finally {
            createdEmail = null;
        }
    }

    /** Quản lý điền form hợp lệ thì có thông báo thành công, nhân viên mới xuất hiện và đăng nhập được. */
    @Test(groups = "smoke", description = "UI_REG_01: Tạo tài khoản nhân viên mới thành công rồi đăng nhập")
    public void registerNewStaff_succeedsAndCanLogin() {
        loginAsManager();
        String email = uniqueEmail();
        createdEmail = email;
        RegisterPage registerPage = new RegisterPage(driver).open();

        assertEquals(registerPage.getTitle(), "Thêm nhân viên");
        assertTrue(registerPage.isEnabledChecked());

        registerPage.register("Nhân viên Selenium", email, "abc123");

        assertEquals(registerPage.getSuccessMessage(), "Đã thêm nhân viên");
        StaffListPage list = new StaffListPage(driver).searchByEmail(email);
        assertTrue(list.isStaffListed(email));
        assertEquals(list.getFullnameOf(email), "Nhân viên Selenium");

        list.logout();
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login(email, "abc123");
        loginPage.waitForUrlContains("/staff/bills");
        assertTrue(loginPage.getHeaderUserText().contains("Nhân viên Selenium"));
    }

    /** Email đã tồn tại (không phân biệt hoa thường) thì server báo lỗi và giữ nguyên ở form. */
    @Test(groups = "regression", description = "UI_REG_02: Đăng ký trùng email báo lỗi")
    public void registerWithDuplicateEmail_showsError() {
        loginAsManager();
        RegisterPage registerPage = new RegisterPage(driver).open();

        registerPage.register("Người trùng email", TestConfig.STAFF_EMAIL.toUpperCase(), "abc123");

        assertEquals(registerPage.getErrorMessage(), "Email đã được sử dụng");
        assertTrue(registerPage.isFormDisplayed());
        assertEquals(registerPage.getTitle(), "Thêm nhân viên");
    }

    /** Mật khẩu ngắn hơn 6 ký tự bị trình duyệt chặn (minlength) nên không gửi form đi. */
    @Test(groups = "regression", description = "UI_REG_03: Mật khẩu dưới 6 ký tự bị chặn bởi validate HTML5")
    public void registerWithShortPassword_isBlockedByBrowser() {
        loginAsManager();
        RegisterPage registerPage = new RegisterPage(driver).open();

        registerPage.fillForm("Nhân viên mật khẩu ngắn", uniqueEmail(), "12345");
        registerPage.submit();

        assertFalse(registerPage.getPasswordValidationMessage().isEmpty());
        assertTrue(registerPage.getCurrentUrl().contains("action=new"));
        assertTrue(registerPage.isFormDisplayed());
    }

    /** Để trống họ tên bị trình duyệt chặn (required) nên không gửi form đi. */
    @Test(groups = "regression", description = "UI_REG_04: Để trống họ tên bị chặn bởi validate HTML5")
    public void registerWithEmptyFullname_isBlockedByBrowser() {
        loginAsManager();
        RegisterPage registerPage = new RegisterPage(driver).open();

        registerPage.fillForm("", uniqueEmail(), "abc123");
        registerPage.submit();

        assertFalse(registerPage.getFullnameValidationMessage().isEmpty());
        assertTrue(registerPage.getCurrentUrl().contains("action=new"));
    }

    private static String uniqueEmail() {
        return "ui.test." + System.currentTimeMillis() + "@polycoffee.com";
    }
}
