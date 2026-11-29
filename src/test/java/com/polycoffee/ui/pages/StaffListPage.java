package com.polycoffee.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object của danh sách nhân viên (/manager/staff): tìm theo email, kiểm tra dòng, xóa nhân viên. */
public class StaffListPage extends BasePage {
    private static final By SEARCH_EMAIL = By.cssSelector("form[method='get'] #email");
    private static final By SEARCH_BUTTON = By.cssSelector("form[method='get'] button[type='submit']");
    private static final By TABLE = By.cssSelector("main table");
    private static final By SUCCESS_ALERT = By.cssSelector("main .alert.ok");

    public StaffListPage(WebDriver driver) {
        super(driver);
    }

    /** Locator dòng của nhân viên theo email (cột thứ 3 là email). */
    private By rowOf(String email) {
        return By.xpath("//main//table//tr[td[3][normalize-space()='" + email + "']]");
    }

    /** Mở danh sách nhân viên (cần đăng nhập quản lý). */
    public StaffListPage open() {
        open("/manager/staff");
        waitVisible(TABLE);
        return this;
    }

    /** Tìm nhân viên theo email rồi chờ bảng kết quả tải lại. */
    public StaffListPage searchByEmail(String email) {
        type(SEARCH_EMAIL, email);
        click(SEARCH_BUTTON);
        waitForUrlContains("email=");
        waitVisible(TABLE);
        return this;
    }

    /** Dòng của nhân viên có email này đang hiển thị trong bảng không (gọi sau khi trang đã tải xong). */
    public boolean isStaffListed(String email) {
        return !driver.findElements(rowOf(email)).isEmpty();
    }

    /** Họ tên hiển thị ở dòng của nhân viên có email này. */
    public String getFullnameOf(String email) {
        return getText(By.xpath("//main//table//tr[td[3][normalize-space()='" + email + "']]/td[2]"));
    }

    /** Xóa nhân viên theo email: bấm Xóa, đồng ý hộp thoại xác nhận, chờ thông báo thành công. */
    public void deleteStaff(String email) {
        click(By.xpath("//main//table//tr[td[3][normalize-space()='" + email + "']]//button[normalize-space()='Xóa']"));
        acceptAlert();
        waitVisible(SUCCESS_ALERT);
    }
}
