package com.polycoffee.ui.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.pages.RegisterPage;
import com.polycoffee.ui.pages.StaffListPage;
import com.polycoffee.ui.support.TestConfig;

/**
 * Kịch bản UI cho "đăng ký" tài khoản (quản lý thêm nhân viên mới) dùng RegisterPage + StaffListPage.
 * Dữ liệu tạo ra có email duy nhất theo thời gian và được xóa sau mỗi test nên không làm bẩn database.
 */
class RegisterTest extends BaseTest {
    /** Email nhân viên tạo trong test hiện tại (null nếu test không tạo), dùng để dọn dẹp. */
    private String createdEmail;

    /** Sau mỗi test: nếu có tạo nhân viên thì đăng nhập quản lý và xóa đi để database trở về như cũ. */
    @AfterEach
    void cleanUpCreatedStaff() {
        if (createdEmail == null) {
            return;
        }
        driver.manage().deleteAllCookies();
        loginAsManager();
        StaffListPage list = new StaffListPage(driver).open().searchByEmail(createdEmail);
        if (list.isStaffListed(createdEmail)) {
            list.deleteStaff(createdEmail);
        }
    }

    /** Quản lý điền form hợp lệ thì có thông báo thành công, nhân viên mới xuất hiện trong danh sách và tự đăng nhập được. */
    @Test
    @DisplayName("UI_REG_01: Tạo tài khoản nhân viên mới thành công rồi đăng nhập bằng tài khoản đó")
    void registerNewStaff_succeedsAndCanLogin() {
        loginAsManager();
        String email = uniqueEmail();
        createdEmail = email;
        RegisterPage registerPage = new RegisterPage(driver).open();

        // Form mới mặc định chọn "Tài khoản hoạt động"
        assertEquals("Thêm nhân viên", registerPage.getTitle());
        assertTrue(registerPage.isEnabledChecked());

        // Điền họ tên, email, mật khẩu hợp lệ và bấm Lưu
        registerPage.register("Nhân viên Selenium", email, "abc123");

        // Kiểm tra: quay về danh sách, có thông báo thành công và nhân viên mới nằm trong bảng
        assertEquals("Đã thêm nhân viên", registerPage.getSuccessMessage());
        StaffListPage list = new StaffListPage(driver).searchByEmail(email);
        assertTrue(list.isStaffListed(email));
        assertEquals("Nhân viên Selenium", list.getFullnameOf(email));

        // Đăng xuất quản lý rồi đăng nhập bằng tài khoản vừa tạo: vào được khu vực nhân viên
        list.logout();
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login(email, "abc123");
        loginPage.waitForUrlContains("/staff/bills");
        assertTrue(loginPage.getHeaderUserText().contains("Nhân viên Selenium"));
    }

    /** Email đã tồn tại (không phân biệt hoa thường) thì server báo lỗi và giữ nguyên ở form. */
    @Test
    @DisplayName("UI_REG_02: Đăng ký trùng email báo lỗi")
    void registerWithDuplicateEmail_showsError() {
        loginAsManager();
        RegisterPage registerPage = new RegisterPage(driver).open();

        // Dùng email của nhân viên mẫu đã có sẵn nhưng viết hoa để thử luôn trường hợp khác hoa thường
        registerPage.register("Người trùng email", TestConfig.STAFF_EMAIL.toUpperCase(), "abc123");

        // Kiểm tra: hiện thông báo lỗi, form vẫn hiển thị, không quay về danh sách
        assertEquals("Email đã được sử dụng", registerPage.getErrorMessage());
        assertTrue(registerPage.isFormDisplayed());
        assertEquals("Thêm nhân viên", registerPage.getTitle());
    }

    /** Mật khẩu ngắn hơn 6 ký tự bị trình duyệt chặn (minlength) nên không gửi form đi. */
    @Test
    @DisplayName("UI_REG_03: Mật khẩu dưới 6 ký tự bị chặn bởi validate HTML5")
    void registerWithShortPassword_isBlockedByBrowser() {
        loginAsManager();
        RegisterPage registerPage = new RegisterPage(driver).open();

        // Điền form với mật khẩu 5 ký tự rồi bấm Lưu
        registerPage.fillForm("Nhân viên mật khẩu ngắn", uniqueEmail(), "12345");
        registerPage.submit();

        // Kiểm tra: ô mật khẩu có thông báo lỗi của trình duyệt, vẫn ở form thêm nhân viên (chưa tạo gì)
        assertFalse(registerPage.getPasswordValidationMessage().isEmpty());
        assertTrue(registerPage.getCurrentUrl().contains("action=new"));
        assertTrue(registerPage.isFormDisplayed());
    }

    /** Để trống họ tên bị trình duyệt chặn (required) nên không gửi form đi. */
    @Test
    @DisplayName("UI_REG_04: Để trống họ tên bị chặn bởi validate HTML5")
    void registerWithEmptyFullname_isBlockedByBrowser() {
        loginAsManager();
        RegisterPage registerPage = new RegisterPage(driver).open();

        // Điền email và mật khẩu hợp lệ nhưng bỏ trống họ tên
        registerPage.fillForm("", uniqueEmail(), "abc123");
        registerPage.submit();

        // Kiểm tra: ô họ tên báo lỗi, không rời khỏi form
        assertFalse(registerPage.getFullnameValidationMessage().isEmpty());
        assertTrue(registerPage.getCurrentUrl().contains("action=new"));
    }

    /** Sinh email duy nhất cho mỗi lần chạy để không đụng dữ liệu có sẵn. */
    private static String uniqueEmail() {
        return "ui.test." + System.currentTimeMillis() + "@polycoffee.com";
    }
}
