package com.polycoffee.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object của form "Thêm nhân viên" (/manager/staff?action=new).
 * PolyCoffee không có đăng ký công khai: tài khoản mới do quản lý tạo, nên đây là trang "đăng ký tài khoản" của web.
 */
public class RegisterPage extends BasePage {
    private static final By FULLNAME = By.id("fullname");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By ENABLED = By.cssSelector("input[name='enabled']");
    private static final By SUBMIT = By.cssSelector("main .card form button[type='submit']");
    private static final By TITLE = By.cssSelector("main h1");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    /** Mở form thêm nhân viên (cần đã đăng nhập bằng tài khoản quản lý). */
    public RegisterPage open() {
        open("/manager/staff?action=new");
        waitVisible(FULLNAME);
        return this;
    }

    /** Điền đủ họ tên, email, mật khẩu rồi bấm Lưu. */
    public void register(String fullname, String email, String password) {
        fillForm(fullname, email, password);
        submit();
    }

    /** Chỉ điền form, không bấm Lưu (dùng để kiểm tra validate phía client). */
    public void fillForm(String fullname, String email, String password) {
        type(FULLNAME, fullname);
        type(EMAIL, email);
        type(PASSWORD, password);
    }

    /** Bấm nút Lưu. */
    public void submit() {
        click(SUBMIT);
    }

    /** Tiêu đề trang, ví dụ "Thêm nhân viên". */
    public String getTitle() {
        return getText(TITLE);
    }

    /** Ô "Tài khoản hoạt động" có đang được chọn không (mặc định khi thêm mới là có). */
    public boolean isEnabledChecked() {
        return waitVisible(ENABLED).isSelected();
    }

    /** Thông báo kiểm tra hợp lệ của trình duyệt trên ô mật khẩu ("" nếu hợp lệ). */
    public String getPasswordValidationMessage() {
        return waitVisible(PASSWORD).getDomProperty("validationMessage");
    }

    /** Thông báo kiểm tra hợp lệ của trình duyệt trên ô họ tên ("" nếu hợp lệ). */
    public String getFullnameValidationMessage() {
        return waitVisible(FULLNAME).getDomProperty("validationMessage");
    }

    /** Form thêm nhân viên có đang hiển thị không. */
    public boolean isFormDisplayed() {
        return isDisplayed(SUBMIT);
    }
}
