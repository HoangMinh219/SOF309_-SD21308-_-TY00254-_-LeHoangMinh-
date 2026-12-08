# BÁO CÁO KIỂM THỬ NÂNG CAO CÙNG AI (SOF309)

> **Dự án:** PolyCoffee – Hệ thống quản lý quán cà phê (Java 17, Jakarta Servlet/JSP, JDBC, MySQL 8, Tomcat 11, Maven)  
> **Sinh viên thực hiện:** Lê Hoàng Minh · **MSSV:** TY00254 · **Lớp:** SD21308  
> **Giảng viên hướng dẫn:** ThS. Trần Quang Bình (`binhtq7`)  
> **Tài liệu liên quan:** [SPECIFICATIONS.md](SPECIFICATIONS.md) · [TEST_PLAN.md](TEST_PLAN.md) · [TEST_CASES.md](TEST_CASES.md) · [SELENIUM_UI_TEST.md](SELENIUM_UI_TEST.md)

---

## I. BẢNG TỔNG HỢP BÁO CÁO (THEO MA TRẬN 3×3 CỦA GIẢNG VIÊN)

| Báo Cáo / Trình bày | JUnit (Unit / Controller) | TestNG (Suite & Data-Driven) | Selenium (UI Automation – POM) |
| :--- | :--- | :--- | :--- |
| **Testcase** | **[11]** **25 mã TC Controller** trong `TEST_CASES.md` (*18 chỉ JUnit* + *7 dùng cả 3 công cụ*) → **47 lượt chạy** | **[12]** **17 kịch bản UI** (`testng.xml`: **8 smoke** + **11 regression** = **19 lượt chạy**, có `@DataProvider` & `dependsOnMethods`) + **1 demo fail** (`testng-demo-fail.xml`) | **[13]** **17 kịch bản giao diện E2E** (`UI_LOGIN_01..06`, `UI_LOGIN_DP`, `UI_REG_01..04`, `UI_CRUD_01..05`, `UI_DEMO_FAIL`) chạy qua 5 Page Objects |
| **Các class đã code** | **[21]** **26 file Java**: **25 class** `TC_*_ControllerTest` (8 package: `auth`, `home`, `category`, `drink`, `staff`, `bill`, `billmanage`, `stats`) + `support/Web.java` | **[22]** **2 file Suite XML** (`testng.xml`, `testng-demo-fail.xml`) + **2 class hạ tầng** (`BaseTest`, `ScreenshotListener`) + **4 class TestNG** (`LoginTest`, `RegisterTest`, `CrudTest`, `ScreenshotDemoTest`) | **[23]** **7 class POM & Core** (`src/test/java/com/polycoffee/ui/`): `pages/` (**5 Page Objects**: `BasePage`, `LoginPage`, `RegisterPage`, `StaffListPage`, `CrudPage`), `support/` (`TestConfig`, `DriverFactory` dùng `ThreadLocal`) |
| **Kết Quả** | **[31]** **47 / 47 PASS** (`0 Fail`, `0 Error`, `0 Skipped`) khi chạy `mvn test` (JDK 17). Job `unit-test` trên GitHub Actions **Pass**. | **[32]** **19 lượt chạy** (`mvn test -Pui`), hỗ trợ lọc `-Dgroups=smoke` (8 ca), tự chụp ảnh lỗi vào `screenshots/` khi fail (`testng-demo-fail.xml`). Tích hợp job `ui-test` trên GitHub Actions CI. | **[33]** Chạy được cả Chrome local và **Chrome Headless trên Ubuntu CI** (Tomcat 11 + MySQL 8), 100% `WebDriverWait` (0 `Thread.sleep`), tự dọn dữ liệu test sau mỗi ca (`@AfterMethod` / `@AfterClass`). |

---

## II. PHẦN 1 – TESTCASE (MỤC 11 · 12 · 13)

### Bảng phân bổ Test Case theo Công cụ (`JUnit` – `TestNG` – `Selenium`)

| Nhóm công cụ | Số lượng | Danh sách mã Test Case |
| :--- | :---: | :--- |
| **Chỉ `JUnit`** | **18 TC** | `TC_HOME_01..02` · `TC_CAT_01..02` · `TC_DRINK_01..04` · `TC_STAFF_01` · `TC_BILL_01..03` · `TC_BILLM_01..02` · `TC_STATS_01..04` |
| **Cả 3 công cụ (`JUnit + TestNG + Selenium`)** | **7 TC** | `TC_AUTH_01..04` · `TC_CAT_03..04` · `TC_STAFF_02` (kiểm thử cả ở tầng Unit JUnit 5 lẫn giao diện TestNG + Selenium POM) |
| **`TestNG + Selenium`** | **17 kịch bản UI** | `UI_LOGIN_01..06`, `UI_LOGIN_DP` (`@DataProvider` 4 bộ), `UI_REG_01..04`, `UI_CRUD_01..05` (`dependsOnMethods`), `UI_DEMO_FAIL` (`ScreenshotListener`) |
| **Tổng cộng** | **25 TC Unit + 17 kịch bản UI** | **42 kịch bản đã có mã kiểm thử tự động (47 lượt JUnit + 19 lượt TestNG UI + 1 demo fail)** |

---

### [11] Testcase – JUnit 5 (Unit Test tầng Controller)
* **Tổng số:** **25 Test Case** (17 Happy Path, 2 Exception, 6 Boundary Value) → **47 lượt chạy** trên 8 module trong [TEST_CASES.md](TEST_CASES.md):
  * `auth/` (4 TC – 9 lượt): `TC_AUTH_01..04` (`@ParameterizedTest` + `@CsvSource` cho 6 bộ dữ liệu biên form đăng nhập).
  * `home/` (2 TC – 2 lượt): `TC_HOME_01..02`.
  * `category/` (4 TC – 8 lượt): `TC_CAT_01..04` (`@ParameterizedTest` biên 100/101 ký tự & trùng tên).
  * `drink/` (4 TC – 8 lượt): `TC_DRINK_01..04` (`@ParameterizedTest` biên tham số `page`).
  * `staff/` (2 TC – 3 lượt): `TC_STAFF_01..02`.
  * `bill/` (3 TC – 6 lượt): `TC_BILL_01..03` (`assertThrows(DataAccessException)`).
  * `billmanage/` (2 TC – 4 lượt): `TC_BILLM_01..02`.
  * `stats/` (4 TC – 7 lượt): `TC_STATS_01..04` (`@ParameterizedTest` ngày sai định dạng, biên `from = to`).

### [12] Testcase – TestNG (Suite, Groups, DataProvider & Listener)
* **Suite chính [`testng.xml`](../testng.xml) — 19 lượt chạy (`8 smoke` + `11 regression`):**
  * **Nhóm `smoke` (8 lượt):** `UI_LOGIN_01`, `UI_LOGIN_02`, `UI_LOGIN_DP` (`@DataProvider("loginAccounts")` 4 tài khoản), `UI_REG_01`, `UI_CRUD_01`.
  * **Nhóm `regression` (11 lượt):** `UI_LOGIN_03..06` (4), `UI_REG_02..04` (3), `UI_CRUD_02` (`dependsOnMethods = UI_CRUD_01`), `UI_CRUD_03` (`dependsOnMethods = UI_CRUD_02`), `UI_CRUD_04..05` (2).
* **Suite demo lỗi [`testng-demo-fail.xml`](../testng-demo-fail.xml) — 1 lượt:** `UI_DEMO_FAIL` (`ScreenshotDemoTest`) cố ý fail để chứng minh `ScreenshotListener` tự chụp ảnh màn hình vào `screenshots/`.

### [13] Testcase – Selenium 4 (UI Automation – POM)
* TestNG điều phối suite/groups/DataProvider/Listener, còn **Selenium 4** điều khiển Chrome qua **5 Page Object** để thực thi **17 kịch bản giao diện** (Đăng nhập/Đăng xuất, Data-Driven đăng nhập, Thêm nhân viên & đăng nhập kiểm chứng, CRUD Loại đồ uống nối chuỗi `dependsOnMethods`, và Demo chụp ảnh lỗi).

---

## III. PHẦN 2 – CÁC CLASS ĐÃ CODE (MỤC 21 · 22 · 23)

### [21] Các class JUnit 5 đã code (`26 file Java`)
Thư mục gốc: `src/test/java/com/polycoffee/`

| Package | Số file | Danh sách class |
| :--- | :---: | :--- |
| `support/` | 1 | `Web.java` (helper giả lập `HttpServletRequest`, `HttpServletResponse`, `HttpSession`) |
| `controllers/auth/` | 4 | `TC_AUTH_01_LoginManagerSuccessControllerTest` .. `TC_AUTH_04_LogoutInvalidatesSessionControllerTest` |
| `controllers/home/` | 2 | `TC_HOME_01_ShowDrinksControllerTest`, `TC_HOME_02_NoDrinksControllerTest` |
| `controllers/category/` | 4 | `TC_CAT_01_ListCategoriesControllerTest` .. `TC_CAT_04_SaveErrorForwardsFormControllerTest` |
| `controllers/drink/` | 4 | `TC_DRINK_01_ListDefaultControllerTest` .. `TC_DRINK_04_CreateDrinkFromFormControllerTest` |
| `controllers/staff/` | 2 | `TC_STAFF_01_SearchStaffControllerTest`, `TC_STAFF_02_CreateStaffControllerTest` |
| `controllers/bill/` | 3 | `TC_BILL_01_CreateBillRedirectsControllerTest` .. `TC_BILL_03_AddItemErrorFlashesAndRedirectsControllerTest` |
| `controllers/billmanage/` | 2 | `TC_BILLM_01_ListAllBillsControllerTest`, `TC_BILLM_02_CancelBillControllerTest` |
| `controllers/stats/` | 4 | `TC_STATS_01_TopDrinksDefaultRangeControllerTest` .. `TC_STATS_04_RevenueSingleDayControllerTest` |

### [22] Các class & file cấu hình TestNG đã code (`6 class Java + 2 file XML`)

| Loại | Đường dẫn / Tên file | Chức năng chính |
| :--- | :--- | :--- |
| **Suite chính** | [`testng.xml`](../testng.xml) | Điều phối `smoke` + `regression` (`preserve-order="true"`), đăng ký `ScreenshotListener` |
| **Suite demo fail** | [`testng-demo-fail.xml`](../testng-demo-fail.xml) | Chạy riêng `ScreenshotDemoTest` để minh họa chụp ảnh khi test FAIL |
| **Base TestNG** | `ui/tests/BaseTest.java` | `@BeforeSuite` kiểm tra web đang chạy, `@BeforeMethod` / `@AfterMethod` mở/đóng Chrome |
| **Listener** | `ui/listeners/ScreenshotListener.java` | Implement `ITestListener`, tự chụp ảnh PNG lưu vào `screenshots/` khi có test fail |
| **Test class** | `ui/tests/LoginTest.java` | `smoke` + `regression` + `@DataProvider("loginAccounts")` (4 tài khoản) |
| **Test class** | `ui/tests/RegisterTest.java` | `smoke` + `regression` + `@AfterMethod` tự xóa nhân viên test |
| **Test class** | `ui/tests/CrudTest.java` | `dependsOnMethods` (`create` → `update` → `delete`) + dọn dữ liệu tự động |
| **Test class** | `ui/tests/ScreenshotDemoTest.java` | Ca cố ý fail để demo `ScreenshotListener` |

### [23] Các class Selenium POM đã code (`7 class Core & Page Object`)
Thư mục gốc: `src/test/java/com/polycoffee/ui/`

| Package | Class | Trách nhiệm |
| :--- | :--- | :--- |
| `ui/support/` | `TestConfig.java` | Cấu hình URL web, tự bật `HEADLESS` khi chạy trên CI (`CI=true`), timeout, tài khoản mẫu |
| `ui/support/` | `DriverFactory.java` | Quản lý `ChromeDriver` theo luồng (`ThreadLocal<WebDriver>`) cho Test & Listener dùng chung |
| `ui/pages/` | `BasePage.java` | Hàm `WebDriverWait` dùng chung (click, type, chờ hiển thị, xử lý hộp thoại `confirm`) |
| `ui/pages/` | `LoginPage.java` | Locator & thao tác đăng nhập, đăng xuất, đọc thông báo lỗi/HTML5 validation |
| `ui/pages/` | `RegisterPage.java` | Locator & thao tác form thêm nhân viên mới |
| `ui/pages/` | `StaffListPage.java` | Tìm nhân viên theo email, xóa nhân viên để dọn dữ liệu sau test |
| `ui/pages/` | `CrudPage.java` | Locator & thao tác thêm, sửa, xóa và kiểm tra dòng trong bảng Loại đồ uống |

---

## IV. PHẦN 3 – KẾT QUẢ KIỂM THỬ (MỤC 31 · 32 · 33)

### [31] Kết quả JUnit 5 (Unit Test)
* **Lệnh thực thi:** `mvn test` (OpenJDK 17, không cần Tomcat/MySQL).
* **Kết quả kiểm chứng thực tế:** `Tests run: 47, Failures: 0, Errors: 0, Skipped: 0` → **47 / 47 PASS (100%)**, `BUILD SUCCESS`.
* **GitHub Actions CI:** Job `unit-test` tự động chạy `mvn -B clean test` và upload `junit-reports`.

### [32] Kết quả TestNG & CI/CD GitHub Actions
* **Suite chính (`mvn test -Pui`):** Chạy 19 lượt (`8 smoke` + `11 regression`), xuất báo cáo HTML tại `target/surefire-reports/index.html` và `emailable-report.html`.
* **Suite demo fail (`mvn test -Pui -Dtestng.suite=testng-demo-fail.xml`):** 1 ca fail có chủ đích, `ScreenshotListener` tự lưu ảnh lỗi vào thư mục `screenshots/`.
* **Pipeline CI/CD ([`.github/workflows/test.yml`](../.github/workflows/test.yml)):** Job `ui-test` (chạy sau `unit-test`) tự động dựng MySQL 8 → nạp `database/polycoffee.sql` → sinh `db.properties` → build `polycoffee.war` → chạy Tomcat 11 → chạy `mvn -B test -Pui` (Chrome Headless) → upload artifact `test-execution-results` (`surefire-reports/`, `screenshots/`, `tomcat/logs/`).

### [33] Kết quả Selenium 4 (UI Automation – POM)
* Toàn bộ 5 Page Object dùng **100% `WebDriverWait`**, không dùng `Thread.sleep()`.
* Chạy ổn định ở cả chế độ có giao diện (local) và Chrome Headless (Ubuntu CI), tự sinh dữ liệu duy nhất theo timestamp và tự xóa sạch trong `@AfterMethod` / `@AfterClass`.

---

## V. LỆNH CHẠY DEMO & MINH CHỨNG AI (Y5 – Y6 ĐIỂM A)

### 1. Các lệnh chạy kiểm thử tại máy
```bash
# 1. Chạy toàn bộ 25 class JUnit 5 Controller Test (47/47 Pass, không cần server)
mvn test

# 2. Chạy nhanh TestNG + Selenium nhóm Smoke (8 lượt chạy)
mvn test -Pui -Dgroups=smoke

# 3. Chạy toàn bộ TestNG + Selenium Suite (19 lượt chạy - smoke + regression)
mvn test -Pui

# 4. Chạy chế độ Chrome ẩn (giống CI)
mvn test -Pui -Dheadless=true

# 5. Demo tự động chụp ảnh lỗi khi test FAIL (ảnh lưu trong screenshots/)
mvn test -Pui -Dtestng.suite=testng-demo-fail.xml
```

### 2. Đầy đủ 6/6 file Minh chứng sử dụng AI (Tiêu chí Y6 – Điểm A)
| STT | File minh chứng | Nội dung chính |
| :---: | :--- | :--- |
| 1 | [01_test_design_ai.md](ai-logs/01_test_design_ai.md) | Thiết kế đặc tả, Test Plan & Test Cases (Tuần 1 – Y2) |
| 2 | [02_junit_script_ai.md](ai-logs/02_junit_script_ai.md) | Viết Unit Test Controller JUnit 5 + Mockito (Tuần 2 – Y3) |
| 3 | [03_selenium_pom_ai.md](ai-logs/03_selenium_pom_ai.md) | Thiết kế khung Selenium POM & nâng cấp TestNG (Tuần 3–4 – Y4) |
| 4 | [04_debug_logs_ai.md](ai-logs/04_debug_logs_ai.md) | Phân tích stack trace JDK/Lombok & `ThreadLocal` Driver (Tuần 5 – Y6) |
| 5 | [05_github_actions_ai.md](ai-logs/05_github_actions_ai.md) | Cấu hình CI/CD GitHub Actions 2 job Unit + UI Headless (Tuần 5 – Y5) |
| 6 | [06_code_review_ai.md](ai-logs/06_code_review_ai.md) | Code review, chuẩn hóa `TEST_CASES.md` & `ReportSof309.md` (Tuần 6 – Y6) |
