package com.polycoffee.ui.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.polycoffee.ui.pages.CrudPage;
import com.polycoffee.ui.pages.LoginPage;
import com.polycoffee.ui.support.DriverFactory;
import com.polycoffee.ui.support.TestConfig;

/**
 * Kịch bản TestNG + Selenium UI cho CRUD "Loại đồ uống" (dùng CrudPage).
 * Luồng Tạo -> Sửa -> Xóa nối bằng dependsOnMethods: bước trước lỗi thì bước sau tự SKIP.
 */
public class CrudTest extends BaseTest {
    private CrudPage crudPage;
    private final List<String> createdInMethod = new ArrayList<>();

    private final String lifecycleOriginalName = uniqueName("Thêm");
    private final String lifecycleUpdatedName = uniqueName("Mới");

    @BeforeMethod(alwaysRun = true)
    public void setUpCrud() {
        loginAsManager();
        crudPage = new CrudPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUpMethodData() {
        if (crudPage == null || createdInMethod.isEmpty()) {
            return;
        }
        try {
            crudPage.openList();
            for (String name : createdInMethod) {
                if (crudPage.isCategoryListed(name)) {
                    crudPage.delete(name);
                }
            }
        } finally {
            createdInMethod.clear();
        }
    }

    @AfterClass(alwaysRun = true)
    public void cleanUpLifecycleData() {
        WebDriver cleanupDriver = DriverFactory.createChrome();
        try {
            new LoginPage(cleanupDriver).open().loginAndWait(TestConfig.MANAGER_EMAIL, TestConfig.PASSWORD);
            CrudPage page = new CrudPage(cleanupDriver).openList();
            if (page.isCategoryListed(lifecycleOriginalName)) {
                page.delete(lifecycleOriginalName);
            }
            if (page.isCategoryListed(lifecycleUpdatedName)) {
                page.delete(lifecycleUpdatedName);
            }
        } finally {
            cleanupDriver.quit();
        }
    }

    /** Bước 1: Thêm loại mới hợp lệ. */
    @Test(groups = "smoke", description = "UI_CRUD_01: Thêm loại đồ uống mới thành công")
    public void createCategory_showsSuccessAndAppearsInList() {
        crudPage.openList().clickAdd();
        assertEquals(crudPage.getFormTitle(), "Thêm loại đồ uống");
        crudPage.save(lifecycleOriginalName);

        assertEquals(crudPage.getSuccessMessage(), "Đã thêm loại đồ uống");
        assertTrue(crudPage.isCategoryListed(lifecycleOriginalName));
    }

    /** Bước 2 (dependsOnMethods): Sửa tên loại vừa tạo ở Bước 1. */
    @Test(groups = "regression", dependsOnMethods = "createCategory_showsSuccessAndAppearsInList",
            description = "UI_CRUD_02: Sửa tên loại đồ uống thành công")
    public void updateCategory_replacesOldName() {
        crudPage.openList().rename(lifecycleOriginalName, lifecycleUpdatedName);

        assertEquals(crudPage.getSuccessMessage(), "Đã cập nhật loại đồ uống");
        assertTrue(crudPage.isCategoryListed(lifecycleUpdatedName));
        assertFalse(crudPage.isCategoryListed(lifecycleOriginalName));
    }

    /** Bước 3 (dependsOnMethods): Xóa loại đã sửa ở Bước 2 (đồng ý hộp thoại confirm). */
    @Test(groups = "regression", dependsOnMethods = "updateCategory_replacesOldName",
            description = "UI_CRUD_03: Xóa loại đồ uống (đồng ý hộp thoại xác nhận)")
    public void deleteCategory_removesRow() {
        crudPage.openList();
        assertTrue(crudPage.isCategoryListed(lifecycleUpdatedName));

        crudPage.delete(lifecycleUpdatedName);

        assertEquals(crudPage.getSuccessMessage(), "Đã xóa loại đồ uống");
        assertFalse(crudPage.isCategoryListed(lifecycleUpdatedName));
    }

    /** Thêm loại trùng tên có sẵn thì server báo lỗi và ở lại form. */
    @Test(groups = "regression", description = "UI_CRUD_04: Thêm loại trùng tên báo lỗi")
    public void createDuplicateCategory_showsError() {
        String name = track(uniqueName("Trùng"));
        crudPage.create(name);

        crudPage.openList().clickAdd();
        crudPage.save(name);

        assertEquals(crudPage.getErrorMessage(), "Tên loại đồ uống đã tồn tại");
        assertTrue(crudPage.isFormDisplayed());
    }

    /** Để trống tên bị trình duyệt chặn (required), không gửi form đi. */
    @Test(groups = "regression", description = "UI_CRUD_05: Để trống tên loại bị chặn bởi validate HTML5")
    public void createCategoryWithEmptyName_isBlockedByBrowser() {
        crudPage.openList().clickAdd();
        crudPage.submit();

        assertFalse(crudPage.getNameValidationMessage().isEmpty());
        assertTrue(crudPage.getCurrentUrl().contains("action=new"));
    }

    private String track(String name) {
        createdInMethod.add(name);
        return name;
    }

    private static String uniqueName(String prefix) {
        return "UI " + prefix + " " + System.currentTimeMillis();
    }
}
