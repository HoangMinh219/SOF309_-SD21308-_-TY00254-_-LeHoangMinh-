# Selenium UI Test (Tuần 3 - Y4 phần 1): Page Object Model

Khung tự động hóa giao diện PolyCoffee bằng Selenium WebDriver 4 + JUnit 5, theo mô hình Page Object Model (POM).

## 1. Cấu trúc

```text
src/test/java/com/polycoffee/ui/
├── support/
│   ├── TestConfig.java      # URL web, headless, thời gian chờ, tài khoản mẫu (ghi đè bằng -D)
│   └── DriverFactory.java   # Tạo ChromeDriver (Selenium Manager tự tải chromedriver)
├── pages/                   # Page Object: CHỈ nơi này chứa locator và thao tác DOM
│   ├── BasePage.java        # WebDriverWait dùng chung (click, type, chờ hiển thị, xử lý confirm)
│   ├── LoginPage.java       # Đăng nhập /login
│   ├── RegisterPage.java    # Form thêm tài khoản nhân viên (web không có đăng ký công khai)
│   ├── StaffListPage.java   # Danh sách nhân viên: tìm theo email, xóa (dọn dữ liệu test)
│   └── CrudPage.java        # CRUD Loại đồ uống: thêm, sửa, xóa, kiểm tra dòng
└── tests/                   # Kịch bản test, không chứa locator
    ├── BaseTest.java        # Mở/đóng Chrome, kiểm tra web đang chạy
    ├── LoginTest.java       # 6 test
    ├── RegisterTest.java    # 4 test
    └── CrudTest.java        # 5 test
```

Quy ước: ưu tiên `By.id`, XPath/CSS dùng dạng tương đối; mọi thao tác chờ bằng `WebDriverWait` + `ExpectedConditions`, **không dùng `Thread.sleep()`**.

## 2. Thư viện

Đã khai báo đủ trong `pom.xml` (`selenium-java` 4.54.0, JUnit 5). **Không cần tải/import thủ công** và không cần cài chromedriver: Selenium Manager tự tải đúng bản. Máy chỉ cần có Google Chrome và JDK 17.

## 3. Cách chạy

1. Khởi động web PolyCoffee (Tomcat 11 + MySQL đã nạp `database/polycoffee.sql`), mặc định test gọi `http://localhost:8080/polycoffee`.
2. Chạy test UI (Chrome tự bật lên, tự gõ phím, tự click):

```bash
mvn test -Pui
```

Tùy chọn:

| Mục đích | Lệnh |
| :--- | :--- |
| Web chạy ở địa chỉ/cổng khác | `mvn test -Pui -Dbase.url=http://localhost:8081/polycoffee` |
| Chạy Chrome ẩn (không hiện cửa sổ) | `mvn test -Pui -Dheadless=true` |
| Chỉ một class | `mvn test -Pui -Dtest=LoginTest` |
| Trong IDE | Mở `LoginTest`/`RegisterTest`/`CrudTest` rồi bấm Run |

`mvn test` (không có `-Pui`) chỉ chạy unit test, bỏ qua test UI (gắn `@Tag("ui")`), nên pipeline CI không cần Chrome hay MySQL.
Nếu chưa bật web, test báo lỗi rõ ràng "Không kết nối được tới web tại ...".

## 4. Danh sách kịch bản

| Mã | Mô tả | Kết quả mong đợi |
| :--- | :--- | :--- |
| UI_LOGIN_01 | Đăng nhập quản lý đúng | Về `/manager/bills`, header có tên người dùng |
| UI_LOGIN_02 | Đăng nhập nhân viên đúng | Về `/staff/bills` |
| UI_LOGIN_03 | Sai mật khẩu | "Sai email hoặc mật khẩu", ở lại `/login`, giữ email |
| UI_LOGIN_04 | Để trống form | Trình duyệt chặn (required), không gửi request |
| UI_LOGIN_05 | Email sai định dạng | Trình duyệt chặn (type=email) |
| UI_LOGIN_06 | Đăng xuất | Về `/login`; vào `/manager/categories` bị chuyển lại `/login` |
| UI_REG_01 | Tạo nhân viên hợp lệ | "Đã thêm nhân viên", hiện trong danh sách, đăng nhập được bằng tài khoản mới |
| UI_REG_02 | Trùng email (khác hoa thường) | "Email đã được sử dụng", ở lại form |
| UI_REG_03 | Mật khẩu dưới 6 ký tự | Trình duyệt chặn (minlength) |
| UI_REG_04 | Bỏ trống họ tên | Trình duyệt chặn (required) |
| UI_CRUD_01 | Thêm loại đồ uống | "Đã thêm loại đồ uống", có trong bảng |
| UI_CRUD_02 | Sửa tên loại | "Đã cập nhật loại đồ uống", tên mới có, tên cũ mất |
| UI_CRUD_03 | Xóa loại (đồng ý confirm) | "Đã xóa loại đồ uống", dòng biến mất |
| UI_CRUD_04 | Thêm loại trùng tên | "Tên loại đồ uống đã tồn tại", ở lại form |
| UI_CRUD_05 | Để trống tên loại | Trình duyệt chặn (required) |

Dữ liệu test dùng tên/email duy nhất theo thời gian và được xóa sau mỗi test, không làm thay đổi dữ liệu mẫu.
