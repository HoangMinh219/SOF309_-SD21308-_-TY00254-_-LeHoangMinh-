package com.polycoffee.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object cho chức năng CRUD "Loại đồ uống" (/manager/categories):
 * danh sách + form thêm/sửa + xóa có hộp thoại xác nhận.
 */
public class CrudPage extends BasePage {
    // Danh sách
    private static final By ADD_BUTTON = By.cssSelector("main a[href*='action=new']");
    private static final By TABLE = By.cssSelector("main table");
    private static final By ANY_ALERT = By.cssSelector("main .alert");
    // Form thêm/sửa
    private static final By NAME_INPUT = By.id("name");
    private static final By SAVE_BUTTON = By.cssSelector("main .card form button[type='submit']");
    private static final By FORM_TITLE = By.cssSelector("main h1");

    public CrudPage(WebDriver driver) {
        super(driver);
    }

    /** Locator dòng của loại có tên chỉ định (cột thứ 2 là tên loại). */
    private By rowOf(String name) {
        return By.xpath("//main//table//tr[td[2][normalize-space()='" + name + "']]");
    }

    // ---------- Danh sách ----------

    /** Mở danh sách loại đồ uống (cần đăng nhập quản lý). */
    public CrudPage openList() {
        open("/manager/categories");
        waitVisible(TABLE);
        return this;
    }

    /** Bấm "+ Thêm loại" để sang form thêm mới. */
    public CrudPage clickAdd() {
        click(ADD_BUTTON);
        waitVisible(NAME_INPUT);
        return this;
    }

    /** Loại có tên này đang hiển thị trong bảng không (gọi sau khi trang đã tải xong). */
    public boolean isCategoryListed(String name) {
        return !driver.findElements(rowOf(name)).isEmpty();
    }

    /** Bấm "Sửa" ở dòng có tên chỉ định để mở form sửa. */
    public CrudPage clickEdit(String name) {
        click(By.xpath("//main//table//tr[td[2][normalize-space()='" + name + "']]//a[normalize-space()='Sửa']"));
        waitVisible(NAME_INPUT);
        return this;
    }

    /** Xóa loại theo tên: bấm Xóa, đồng ý hộp thoại xác nhận, chờ trang tải lại có thông báo. */
    public void delete(String name) {
        click(By.xpath("//main//table//tr[td[2][normalize-space()='" + name + "']]//button[normalize-space()='Xóa']"));
        acceptAlert();
        waitVisible(ANY_ALERT);
    }

    // ---------- Form thêm / sửa ----------

    /** Điền tên rồi bấm Lưu (không chờ kết quả). */
    public void save(String name) {
        fillName(name);
        submit();
    }

    /** Thêm mới một loại: mở danh sách, bấm Thêm, nhập tên, Lưu, chờ thông báo thành công. */
    public void create(String name) {
        openList();
        clickAdd();
        save(name);
        waitVisible(By.cssSelector("main .alert.ok"));
    }

    /** Đổi tên một loại: mở form sửa, nhập tên mới, Lưu, chờ thông báo thành công. */
    public void rename(String oldName, String newName) {
        clickEdit(oldName);
        save(newName);
        waitVisible(By.cssSelector("main .alert.ok"));
    }

    /** Chỉ điền tên, không bấm Lưu (kiểm tra validate phía client). */
    public void fillName(String name) {
        type(NAME_INPUT, name);
    }

    /** Bấm nút Lưu. */
    public void submit() {
        click(SAVE_BUTTON);
    }

    /** Tiêu đề form, "Thêm loại đồ uống" hoặc "Sửa loại đồ uống". */
    public String getFormTitle() {
        return getText(FORM_TITLE);
    }

    /** Thông báo kiểm tra hợp lệ của trình duyệt trên ô tên ("" nếu hợp lệ). */
    public String getNameValidationMessage() {
        return waitVisible(NAME_INPUT).getDomProperty("validationMessage");
    }

    /** Form thêm/sửa có đang hiển thị không. */
    public boolean isFormDisplayed() {
        return isDisplayed(SAVE_BUTTON);
    }
}
