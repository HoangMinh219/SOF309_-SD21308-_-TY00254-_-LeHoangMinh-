package com.polycoffee.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object của trang Đăng nhập (/login). */
public class LoginPage extends BasePage {
    // Locator: ưu tiên By.id, nút submit dùng CSS tương đối
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.cssSelector(".login form button[type='submit']");
    private static final By TITLE = By.cssSelector(".login h1");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Mở trang đăng nhập và chờ form hiển thị. */
    public LoginPage open() {
        open("/login");
        waitVisible(EMAIL);
        return this;
    }

    /** Nhập email và mật khẩu rồi bấm Đăng nhập (không chờ kết quả, để test tự kiểm tra). */
    public void login(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(SUBMIT);
    }

    /** Đăng nhập rồi chờ rời khỏi trang /login (dùng khi chắc chắn đăng nhập thành công). */
    public void loginAndWait(String email, String password) {
        login(email, password);
        wait.until(d -> !d.getCurrentUrl().contains("/login"));
    }

    /** Bấm Đăng nhập khi để trống form (để kiểm tra validate HTML5 phía client). */
    public void submitEmpty() {
        click(SUBMIT);
    }

    /** Tiêu đề của form đăng nhập. */
    public String getTitle() {
        return getText(TITLE);
    }

    /** Giá trị hiện đang có trong ô email (server giữ lại email khi đăng nhập sai). */
    public String getEmailValue() {
        return waitVisible(EMAIL).getDomProperty("value");
    }

    /** Thông báo kiểm tra hợp lệ của trình duyệt trên ô email ("" nếu hợp lệ). */
    public String getEmailValidationMessage() {
        return waitVisible(EMAIL).getDomProperty("validationMessage");
    }

    /** Form đăng nhập có đang hiển thị không. */
    public boolean isLoginFormDisplayed() {
        return isDisplayed(SUBMIT);
    }
}
