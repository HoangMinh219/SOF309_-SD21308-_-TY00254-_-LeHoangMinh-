package com.polycoffee.ui.pages;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.polycoffee.ui.support.TestConfig;

/**
 * Lớp cha của mọi Page Object. Chứa locator dùng chung (header, thông báo) và các hàm thao tác
 * bọc WebDriverWait để xử lý bất đồng bộ, tuyệt đối không dùng Thread.sleep().
 * Quy tắc POM: locator và thao tác DOM chỉ nằm trong package pages, lớp test không tự gọi By/findElement.
 */
public abstract class BasePage {
    // Locator dùng chung cho mọi trang (header + thông báo trong _header.jspf)
    private static final By FLASH_SUCCESS = By.cssSelector("main .alert.ok");
    private static final By FLASH_ERROR = By.cssSelector("main .alert.error");
    private static final By USER_INFO = By.cssSelector("header.top .user");
    private static final By LOGOUT_LINK = By.cssSelector("header.top .user a[href$='/logout']");
    private static final By LOGIN_LINK = By.cssSelector("header.top .user a[href$='/login']");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.WAIT_SECONDS));
    }

    // ---------- Điều hướng ----------

    /** Mở một đường dẫn tương đối so với địa chỉ gốc của web, ví dụ "/login". */
    protected void open(String path) {
        driver.get(TestConfig.BASE_URL + path);
    }

    /** Lấy URL hiện tại của trình duyệt. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Chờ cho tới khi URL chứa đoạn chỉ định (dùng sau khi submit form có redirect). */
    public void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    // ---------- Thao tác DOM có chờ ----------

    /** Chờ phần tử hiển thị rồi trả về. */
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Chờ phần tử sẵn sàng để bấm rồi bấm. */
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Chờ ô nhập hiển thị, xóa nội dung cũ rồi gõ giá trị mới. */
    protected void type(By locator, String text) {
        WebElement input = waitVisible(locator);
        input.clear();
        input.sendKeys(text);
    }

    /** Lấy chữ hiển thị của phần tử sau khi chờ nó xuất hiện. */
    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    /** Kiểm tra phần tử có xuất hiện trong thời gian chờ hay không (không ném lỗi nếu không có). */
    protected boolean isDisplayed(By locator) {
        try {
            waitVisible(locator);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Chờ hộp thoại confirm/alert của trình duyệt xuất hiện và bấm OK (Accept). */
    protected void acceptAlert() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();
    }

    // ---------- Thành phần dùng chung trên header / thông báo ----------

    /** Chờ và đọc thông báo thành công (flash) ở đầu trang, ví dụ "Đã thêm loại đồ uống". */
    public String getSuccessMessage() {
        return getText(FLASH_SUCCESS);
    }

    /** Chờ và đọc thông báo lỗi ở đầu trang. */
    public String getErrorMessage() {
        return getText(FLASH_ERROR);
    }

    /** Đã đăng nhập hay chưa, dựa vào việc header có liên kết Đăng xuất. */
    public boolean isLoggedIn() {
        return isDisplayed(LOGOUT_LINK);
    }

    /** Chưa đăng nhập, dựa vào việc header có liên kết Đăng nhập (chờ có điều kiện nên không phải đợi hết timeout). */
    public boolean isLoggedOut() {
        return isDisplayed(LOGIN_LINK);
    }

    /** Chữ hiển thị ở góc phải header (họ tên người dùng + liên kết). */
    public String getHeaderUserText() {
        return getText(USER_INFO);
    }

    /** Bấm liên kết Đăng xuất trên header và chờ trở về trang đăng nhập. */
    public void logout() {
        click(LOGOUT_LINK);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_LINK));
    }

    /** Mở trực tiếp một URL tương đối (dùng để thử truy cập trang khi chưa/đã đăng nhập). */
    public void goTo(String path) {
        open(path);
    }
}
