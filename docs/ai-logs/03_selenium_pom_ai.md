# Nhật ký AI: Thiết kế khung Selenium Page Object Model & Nâng cấp TestNG (Tuần 3–4 - Y4)

## 1. Ngữ cảnh & Mục tiêu
- Xây dựng khung tự động hóa kiểm thử giao diện (UI) cho dự án **PolyCoffee** theo mô hình **Page Object Model (POM)** với Selenium WebDriver 4, tách biệt rõ tầng `pages/` (chứa locator & thao tác DOM) và tầng `tests/` (kịch bản kiểm thử & assertion).
- Nâng cấp toàn bộ kịch bản UI sang **TestNG** (`testng.xml`, `groups = "smoke" / "regression"`, `@DataProvider`, `dependsOnMethods`, và `ScreenshotListener` implement `ITestListener` tự chụp ảnh khi fail).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy thiết kế khung Selenium 4 theo mô hình Page Object Model (POM) cho web PolyCoffee gồm `BasePage`, `LoginPage`, `RegisterPage`, `StaffListPage`, `CrudPage`, không dùng `Thread.sleep` mà dùng `WebDriverWait`. Sau đó nâng cấp tầng `ui/tests/` sang TestNG với `groups` (smoke/regression), `@DataProvider` cho đăng nhập nhiều tài khoản, `dependsOnMethods` cho luồng CRUD loại đồ uống và `ScreenshotListener` tự chụp ảnh lưu vào `screenshots/` khi fail."

## 3. Kết quả do AI sinh ra (Raw Output)
- AI đề xuất kiến trúc 4 gói con trong `src/test/java/com/polycoffee/ui/`:
  - `support/`: `TestConfig`, `DriverFactory` (dùng `ThreadLocal<WebDriver>`).
  - `pages/`: `BasePage` (chứa các helper `WebDriverWait`), `LoginPage`, `RegisterPage`, `StaffListPage`, `CrudPage`.
  - `listeners/`: `ScreenshotListener` (`ITestListener` chụp ảnh PNG bằng `TakesScreenshot`).
  - `tests/`: `BaseTest`, `LoginTest`, `RegisterTest`, `CrudTest`, `ScreenshotDemoTest`.
- Tạo 2 file cấu hình suite: `testng.xml` (chạy `smoke` + `regression`) và `testng-demo-fail.xml` (demo chụp ảnh lỗi).

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Điểm AI sinh chưa khớp ban đầu:**
  1. Một số locator XPath ban đầu viết dài và cứng theo thứ tự thẻ `div`.
  2. Chưa dọn dữ liệu sau khi chạy chuỗi `dependsOnMethods` trong `CrudTest`, dễ làm tích rác trong bảng `categories` nếu test dừng giữa chừng.
  3. Cần đảm bảo `BaseTest` kiểm tra kết nối tới `http://localhost:8080/polycoffee/login` ở `@BeforeSuite` để báo lỗi rõ ràng nếu quên bật Tomcat.
- **Bản hoàn thiện sau khi sửa:**
  - Ưu tiên `By.id` và CSS/XPath tương đối ngắn gọn trong 5 Page Object.
  - Bổ sung `@AfterMethod cleanUpMethodData()` và `@AfterClass cleanUpLifecycleData()` trong `CrudTest`, cùng `@AfterMethod cleanUpCreatedStaff()` trong `RegisterTest` để dữ liệu mẫu luôn sạch.
  - Cấu hình `pom.xml` tách biệt `surefire-junit-platform` (mặc định `mvn test`) và `surefire-testng` (profile `mvn test -Pui`).
