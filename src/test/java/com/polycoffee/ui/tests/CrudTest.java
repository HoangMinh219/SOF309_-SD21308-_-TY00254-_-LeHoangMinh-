package com.polycoffee.ui.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.ui.pages.CrudPage;

/**
 * Kịch bản UI cho CRUD "Loại đồ uống" dùng CrudPage.
 * Mỗi test tự tạo dữ liệu có tên duy nhất và dọn sạch sau khi chạy xong.
 */
class CrudTest extends BaseTest {
    private CrudPage crudPage;
    /** Các loại đã tạo trong test hiện tại, sẽ bị xóa ở @AfterEach nếu còn tồn tại. */
    private final List<String> createdNames = new ArrayList<>();

    /** Trước mỗi test: đăng nhập quản lý và tạo đối tượng CrudPage. */
    @BeforeEach
    void setUp() {
        loginAsManager();
        crudPage = new CrudPage(driver);
    }

    /** Sau mỗi test: xóa các loại đã tạo (nếu còn) để database không bị tích rác. */
    @AfterEach
    void cleanUp() {
        crudPage.openList();
        for (String name : createdNames) {
            if (crudPage.isCategoryListed(name)) {
                crudPage.delete(name);
            }
        }
    }

    /** Thêm loại mới hợp lệ thì có thông báo thành công và tên loại xuất hiện trong danh sách. */
    @Test
    @DisplayName("UI_CRUD_01: Thêm loại đồ uống mới thành công")
    void createCategory_showsSuccessAndAppearsInList() {
        String name = track(uniqueName("Thêm"));

        // Mở danh sách, bấm Thêm, nhập tên và Lưu
        crudPage.openList().clickAdd();
        assertEquals("Thêm loại đồ uống", crudPage.getFormTitle());
        crudPage.save(name);

        // Kiểm tra: có thông báo thành công và dòng mới nằm trong bảng
        assertEquals("Đã thêm loại đồ uống", crudPage.getSuccessMessage());
        assertTrue(crudPage.isCategoryListed(name));
    }

    /** Sửa tên một loại thì tên mới xuất hiện, tên cũ biến mất khỏi danh sách. */
    @Test
    @DisplayName("UI_CRUD_02: Sửa tên loại đồ uống thành công")
    void updateCategory_replacesOldName() {
        String oldName = track(uniqueName("Cũ"));
        String newName = track(uniqueName("Mới"));
        crudPage.create(oldName);

        // Bấm Sửa ở dòng vừa tạo, đổi tên rồi Lưu
        crudPage.rename(oldName, newName);

        // Kiểm tra: thông báo cập nhật, tên mới có mặt, tên cũ không còn
        assertEquals("Đã cập nhật loại đồ uống", crudPage.getSuccessMessage());
        assertTrue(crudPage.isCategoryListed(newName));
        assertFalse(crudPage.isCategoryListed(oldName));
    }

    /** Xóa loại chưa có đồ uống: xác nhận hộp thoại thì dòng bị xóa khỏi danh sách. */
    @Test
    @DisplayName("UI_CRUD_03: Xóa loại đồ uống (đồng ý hộp thoại xác nhận)")
    void deleteCategory_removesRow() {
        String name = track(uniqueName("Xóa"));
        crudPage.create(name);
        assertTrue(crudPage.isCategoryListed(name));

        // Bấm Xóa, đồng ý hộp thoại confirm
        crudPage.delete(name);

        // Kiểm tra: thông báo đã xóa và dòng không còn trong bảng
        assertEquals("Đã xóa loại đồ uống", crudPage.getSuccessMessage());
        assertFalse(crudPage.isCategoryListed(name));
    }

    /** Thêm loại trùng tên có sẵn thì server báo lỗi và ở lại form (kèm tên đã nhập). */
    @Test
    @DisplayName("UI_CRUD_04: Thêm loại trùng tên báo lỗi")
    void createDuplicateCategory_showsError() {
        String name = track(uniqueName("Trùng"));
        crudPage.create(name);

        // Thêm lần nữa với đúng tên đó
        crudPage.openList().clickAdd();
        crudPage.save(name);

        // Kiểm tra: hiện lỗi trùng tên, form vẫn hiển thị
        assertEquals("Tên loại đồ uống đã tồn tại", crudPage.getErrorMessage());
        assertTrue(crudPage.isFormDisplayed());
    }

    /** Để trống tên bị trình duyệt chặn (required), không gửi form đi. */
    @Test
    @DisplayName("UI_CRUD_05: Để trống tên loại bị chặn bởi validate HTML5")
    void createCategoryWithEmptyName_isBlockedByBrowser() {
        // Mở form thêm, để trống tên và bấm Lưu
        crudPage.openList().clickAdd();
        crudPage.submit();

        // Kiểm tra: ô tên có thông báo lỗi của trình duyệt và vẫn ở trang form
        assertFalse(crudPage.getNameValidationMessage().isEmpty());
        assertTrue(crudPage.getCurrentUrl().contains("action=new"));
    }

    /** Ghi nhớ tên để dọn dẹp ở @AfterEach, trả lại chính tên đó cho tiện dùng. */
    private String track(String name) {
        createdNames.add(name);
        return name;
    }

    /** Tên duy nhất theo thời gian, tối đa 100 ký tự theo ràng buộc của hệ thống. */
    private static String uniqueName(String prefix) {
        return "UI " + prefix + " " + System.currentTimeMillis();
    }
}
