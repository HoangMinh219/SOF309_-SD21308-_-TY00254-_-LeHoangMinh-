# BÁO CÁO KIỂM THỬ NÂNG CAO CÙNG AI (SOF309)

> **Dự án:** PolyCoffee – Hệ thống quản lý quán cà phê (Java 17, Jakarta Servlet/JSP, JDBC, MySQL 8, Tomcat 11, Maven)  
> **Sinh viên thực hiện:** Lê Hoàng Minh · **MSSV:** TY00254 · **Lớp:** SD21308  
> **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (`binhtq7`)  
> **Tài liệu liên quan:** [SPECIFICATIONS.md](SPECIFICATIONS.md) · [TEST_PLAN.md](TEST_PLAN.md) · [TEST_CASES.md](TEST_CASES.md) · [SELENIUM_UI_TEST.md](SELENIUM_UI_TEST.md)

---

## I. BẢNG TỔNG HỢP BÁO CÁO (THEO MA TRẬN 3×3 CỦA GIẢNG VIÊN)

| Báo Cáo / Trình bày | JUnit (Unit / Controller) | TestNG | Selenium (UI Automation – POM) |
| :--- | :--- | :--- | :--- |
| **Testcase** | **[11]** **25 mã TC Controller** trong `TEST_CASES.md` (*18 chỉ JUnit* + *7 có kiểm thử lại trên UI*) → **47 lượt chạy** | **[12]** **Chưa triển khai** *(hiện toàn bộ 15 ca UI đang chạy bằng JUnit 5 `@Tag("ui")`)* | **[13]** **15 kịch bản UI POM** trong `SELENIUM_UI_TEST.md` & `TEST_CASES.md` (`UI_LOGIN_01..06`, `UI_REG_01..04`, `UI_CRUD_01..05`) |
| **Các class đã code** | **[21]** **26 file Java**: **25 class** `TC_*_ControllerTest` (8 package: `auth`, `home`, `category`, `drink`, `staff`, `bill`, `billmanage`, `stats`) + `support/Web.java` | **[22]** **Chưa có** `testng.xml` và class TestNG | **[23]** **11 file Java** (`src/test/java/com/polycoffee/ui/`): `pages/` (**5 Page Objects**: `BasePage`, `LoginPage`, `RegisterPage`, `StaffListPage`, `CrudPage`), `support/` (`TestConfig`, `DriverFactory`), `tests/` (`BaseTest`, `LoginTest`, `RegisterTest`, `CrudTest`) |
| **Kết Quả** | **[31]** **47 / 47 PASS** (`0 Fail`, `0 Error`, `0 Skipped`) khi chạy `mvn test` (JDK 17). Tích hợp CI GitHub Actions (`.github/workflows/test.yml`). | **[32]** **Chưa có kết quả** *(chưa tích hợp TestNG suite & Listener)* | **[33]** **Sẵn sàng chạy local** bằng `mvn test -Pui` (cần Tomcat 11 + MySQL 8 đang chạy), 100% `WebDriverWait` (0 `Thread.sleep`), tự dọn dữ liệu test sau mỗi ca (`@AfterEach`). |

---

## II. PHẦN 1 – TESTCASE (MỤC 11 · 12 · 13)

### Bảng phân bổ Test Case theo Công cụ (`JUnit` – `TestNG` – `Selenium`)

| Nhóm công cụ | Số lượng | Danh sách mã Test Case |
| :--- | :---: | :--- |
| **Chỉ `JUnit`** | **18 TC** | `TC_HOME_01..02` · `TC_CAT_01..02` · `TC_DRINK_01..04` · `TC_STAFF_01` · `TC_BILL_01..03` · `TC_BILLM_01..02` · `TC_STATS_01..04` |
| **`JUnit + Selenium`** | **7 TC Unit + 15 TC UI** | Unit có kiểm tra lại trên UI: `TC_AUTH_01..04`, `TC_CAT_03..04`, `TC_STAFF_02`<br>UI POM: `UI_LOGIN_01..06`, `UI_REG_01..04`, `UI_CRUD_01..05` |
| **`TestNG` / Cả 3 công cụ** | **0** | Chưa triển khai TestNG trong repo này |
| **Tổng cộng** | **25 TC Unit + 15 TC UI** | **40 test case đã có mã kiểm thử tự động** |

---

### [11] Testcase – JUnit 5 (Unit Test tầng Controller)
* **Tổng số:** **25 Test Case** (17 Happy Path, 2 Exception, 6 Boundary Value) → **47 lượt chạy** trên 8 module trong [TEST_CASES.md](TEST_CASES.md):
  * `auth/` (4 TC – 9 lượt): `TC_AUTH_01..04` (đăng nhập quản lý/nhân viên, biên form đăng nhập bằng `@ParameterizedTest`, đăng xuất).
  * `home/` (2 TC – 2 lượt): `TC_HOME_01..02` (hiển thị thực đơn & biên danh sách rỗng).
  * `category/` (4 TC – 8 lượt): `TC_CAT_01..04` (danh sách, 404 khi sửa ID lạ, thêm/sửa, biên form 100/101 ký tự & trùng tên bằng `@ParameterizedTest`).
  * `drink/` (4 TC – 8 lượt): `TC_DRINK_01..04` (danh sách mặc định, lọc kết hợp, tham số `page` sai bằng `@ParameterizedTest`, thêm đồ uống).
  * `staff/` (2 TC – 3 lượt): `TC_STAFF_01..02` (tìm kiếm nhân viên, thêm nhân viên mới).
  * `bill/` (3 TC – 6 lượt): `TC_BILL_01..03` (tạo phiếu, xem chi tiết, xử lý 4 loại ngoại lệ gồm `assertThrows(DataAccessException)`).
  * `billmanage/` (2 TC – 4 lượt): `TC_BILLM_01..02` (xem danh sách hóa đơn, hủy hóa đơn & action lỗi 400).
  * `stats/` (4 TC – 7 lượt): `TC_STATS_01..04` (top 5 mặc định/tùy chọn, ngày sai định dạng bằng `@ParameterizedTest`, doanh thu biên 1 ngày `from = to`).
* **Kỹ thuật nổi bật:** `@ParameterizedTest` + `@CsvSource`, `@Timeout`, `assertThrows()`, Mockito giả lập Servlet & Service/DAO qua `support/Web.java`.

### [12] Testcase – TestNG
* **Hiện trạng:** Repo chưa tích hợp TestNG (`testng.xml`, `@DataProvider`, `groups`, `dependsOnMethods`, `ITestListener` chụp ảnh khi fail). Toàn bộ kịch bản UI hiện được chạy thông qua JUnit 5 (`@Tag("ui")`) kết hợp Maven profile `-Pui`.

### [13] Testcase – Selenium 4 (UI Automation – POM)
* **Tổng số:** **15 kịch bản UI** mô tả chi tiết tại [SELENIUM_UI_TEST.md](SELENIUM_UI_TEST.md) và mục 3.9 của [TEST_CASES.md](TEST_CASES.md):
  * **Đăng nhập / Đăng xuất (`LoginTest` – 6 ca):** `UI_LOGIN_01..06` (đăng nhập quản lý/nhân viên, sai mật khẩu, validate HTML5 để trống/sai định dạng email, đăng xuất & chặn truy cập trang quản lý).
  * **Thêm tài khoản nhân viên (`RegisterTest` – 4 ca):** `UI_REG_01..04` (tạo mới & đăng nhập lại được, trùng email không phân biệt hoa thường, validate HTML5 mật khẩu < 6 ký tự & trống họ tên).
  * **CRUD Loại đồ uống (`CrudTest` – 5 ca):** `UI_CRUD_01..05` (thêm mới, sửa tên, xóa có hộp thoại confirm, báo lỗi trùng tên, validate HTML5 trống tên).

---

## III. PHẦN 2 – CÁC CLASS ĐÃ CODE (MỤC 21 · 22 · 23)

### [21] Các class JUnit 5 đã code (`26 file Java`)
Thư mục gốc: `src/test/java/com/polycoffee/`

| Package | Số file | Danh sách class |
| :--- | :---: | :--- |
| `support/` | 1 | `Web.java` (helper tạo mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`) |
| `controllers/auth/` | 4 | `TC_AUTH_01_LoginManagerSuccessControllerTest`, `TC_AUTH_02_LoginStaffSuccessControllerTest`, `TC_AUTH_03_LoginFailureForwardControllerTest`, `TC_AUTH_04_LogoutInvalidatesSessionControllerTest` |
| `controllers/home/` | 2 | `TC_HOME_01_ShowDrinksControllerTest`, `TC_HOME_02_NoDrinksControllerTest` |
| `controllers/category/` | 4 | `TC_CAT_01_ListCategoriesControllerTest`, `TC_CAT_02_EditNotFoundControllerTest`, `TC_CAT_03_CreateCategoryControllerTest`, `TC_CAT_04_SaveErrorForwardsFormControllerTest` |
| `controllers/drink/` | 4 | `TC_DRINK_01_ListDefaultControllerTest`, `TC_DRINK_02_SearchByNameCategoryStatusControllerTest`, `TC_DRINK_03_InvalidPageParamControllerTest`, `TC_DRINK_04_CreateDrinkFromFormControllerTest` |
| `controllers/staff/` | 2 | `TC_STAFF_01_SearchStaffControllerTest`, `TC_STAFF_02_CreateStaffControllerTest` |
| `controllers/bill/` | 3 | `TC_BILL_01_CreateBillRedirectsControllerTest`, `TC_BILL_02_ViewBillControllerTest`, `TC_BILL_03_AddItemErrorFlashesAndRedirectsControllerTest` |
| `controllers/billmanage/` | 2 | `TC_BILLM_01_ListAllBillsControllerTest`, `TC_BILLM_02_CancelBillControllerTest` |
| `controllers/stats/` | 4 | `TC_STATS_01_TopDrinksDefaultRangeControllerTest`, `TC_STATS_02_TopDrinksCustomRangeControllerTest`, `TC_STATS_03_InvalidDateFormatControllerTest`, `TC_STATS_04_RevenueSingleDayControllerTest` |

### [22] Các class TestNG đã code
* **Chưa có** (chưa tạo `testng.xml`, listener hay class dùng `org.testng`).

### [23] Các class Selenium POM đã code (`11 file Java`)
Thư mục gốc: `src/test/java/com/polycoffee/ui/`

| Package | Class | Trách nhiệm |
| :--- | :--- | :--- |
| `ui/support/` | `TestConfig.java` | Cấu hình URL web (`http://localhost:8080/polycoffee`), chế độ headless, timeout, tài khoản mẫu |
| `ui/support/` | `DriverFactory.java` | Khởi tạo `ChromeDriver` (Selenium Manager tự tải `chromedriver`) |
| `ui/pages/` | `BasePage.java` | Hàm `WebDriverWait` dùng chung (click, type, chờ hiển thị, xử lý hộp thoại `confirm`) |
| `ui/pages/` | `LoginPage.java` | Locator & thao tác đăng nhập, đăng xuất, đọc thông báo lỗi/HTML5 validation |
| `ui/pages/` | `RegisterPage.java` | Locator & thao tác form thêm nhân viên mới |
| `ui/pages/` | `StaffListPage.java` | Tìm nhân viên theo email, xóa nhân viên để dọn dữ liệu sau test |
| `ui/pages/` | `CrudPage.java` | Locator & thao tác thêm, sửa, xóa và kiểm tra dòng trong bảng Loại đồ uống |
| `ui/tests/` | `BaseTest.java` | Gắn `@Tag("ui")`, mở/đóng Chrome, kiểm tra web đang chạy trước khi test |
| `ui/tests/` | `LoginTest.java` | 6 kịch bản `UI_LOGIN_01..06` |
| `ui/tests/` | `RegisterTest.java` | 4 kịch bản `UI_REG_01..04` + `@AfterEach cleanUpCreatedStaff()` |
| `ui/tests/` | `CrudTest.java` | 5 kịch bản `UI_CRUD_01..05` + `@AfterEach cleanUp()` |

---

## IV. PHẦN 3 – KẾT QUẢ KIỂM THỬ (MỤC 31 · 32 · 33)

### [31] Kết quả JUnit 5 (Unit Test)
* **Lệnh thực thi:** `mvn test` (OpenJDK 17, không cần Tomcat/MySQL).
* **Kết quả kiểm chứng thực tế:**
  * `Tests run: 47, Failures: 0, Errors: 0, Skipped: 0` → **47 / 47 lượt chạy PASS (100%)**, `BUILD SUCCESS`.
* **CI/CD GitHub Actions ([`.github/workflows/test.yml`](../.github/workflows/test.yml)):** Tự động chạy `mvn clean test` trên `ubuntu-latest` (JDK 17) và upload artifact `test-reports` (`target/surefire-reports/`).

### [32] Kết quả TestNG
* **Chưa có** (chưa triển khai TestNG trong dự án).

### [33] Kết quả Selenium 4 (UI Automation – POM)
* **Lệnh thực thi:** `mvn test -Pui` (yêu cầu khởi động trước PolyCoffee trên Tomcat 11 + MySQL 8 nạp `database/polycoffee.sql`).
* Có thể chạy chế độ ẩn trình duyệt: `mvn test -Pui -Dheadless=true` hoặc chạy riêng 1 class: `mvn test -Pui -Dtest=LoginTest`.
* Toàn bộ Page Object dùng 100% `WebDriverWait`, không dùng `Thread.sleep()`, tự sinh dữ liệu duy nhất theo timestamp và tự xóa sạch trong `@AfterEach`.

---

## V. LỆNH CHẠY DEMO & MINH CHỨNG AI (AI-LOGS)

### 1. Lệnh chạy demo tại máy
```bash
# 1. Chạy toàn bộ 25 class JUnit 5 Controller Test (47/47 Pass, không cần server)
mvn test

# 2. Chạy toàn bộ 15 kịch bản Selenium UI POM (cần Tomcat + MySQL đang chạy)
mvn test -Pui

# 3. Chạy nhanh riêng 1 class UI (ví dụ LoginTest)
mvn test -Pui -Dtest=LoginTest
```

### 2. File minh chứng AI hiện có trong `docs/ai-logs/`
* [01_test_design_ai.md](ai-logs/01_test_design_ai.md) – Nhật ký AI thiết kế đặc tả, Test Plan và Test Cases.
* [02_junit_script_ai.md](ai-logs/02_junit_script_ai.md) – Nhật ký AI viết Unit Test Controller bằng JUnit 5 + Mockito.
