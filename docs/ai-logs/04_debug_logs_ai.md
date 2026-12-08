# Nhật ký AI: Phân tích & Debug lỗi biên dịch JDK / Lombok và quản lý Driver khi chụp ảnh lỗi (Tuần 5 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Trong quá trình chạy `mvn test` trên máy cá nhân có nhiều phiên bản JDK và khi tích hợp `ScreenshotListener` vào TestNG, phát sinh 2 vấn đề cần phân tích stack trace và xử lý triệt để:
  1. Lỗi biên dịch `Fatal error compiling: java.lang.ExceptionInInitializerError: com.sun.tools.javac.tree.EndPosTable` khi Maven dùng JDK mới hơn JDK 17 với Lombok.
  2. `ScreenshotListener.onTestFailure()` không lấy được `WebDriver` nếu `BaseTest` đóng trình duyệt trước hoặc chỉ lưu `driver` trong biến instance.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Khi chạy `mvn test` trên project PolyCoffee gặp lỗi `java.lang.ExceptionInInitializerError: com.sun.tools.javac.tree.EndPosTable` và khi chạy TestNG `ITestListener` thì `driver` bị `null` trong `onTestFailure`. Hãy phân tích nguyên nhân từ stack trace và đề xuất cách sửa chuẩn."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Nguyên nhân 1:** Phiên bản Lombok trong `pom.xml` không tương thích với `javac` của JDK 23+/25 mặc định trên máy, trong khi `<maven.compiler.release>` của dự án là `17`.
- **Nguyên nhân 2:** `ITestListener.onTestFailure()` chạy bên ngoài instance test class; nếu không dùng `ThreadLocal<WebDriver>` tập trung ở `DriverFactory` thì listener không truy cập được trình duyệt đang mở trước khi `@AfterMethod` đóng nó.
- **Đề xuất sửa:**
  1. Chạy Maven bằng đúng **OpenJDK 17** (`JAVA_HOME` trỏ về JDK 17) và khai báo rõ `annotationProcessorPaths` trong `maven-compiler-plugin`.
  2. Quản lý `WebDriver` bằng `ThreadLocal<WebDriver>` trong `DriverFactory` (`initDriver()`, `getDriver()`, `quitDriver()`), để `ScreenshotListener` gọi `DriverFactory.getDriver()` chụp ảnh xong rồi `@AfterMethod` mới gọi `DriverFactory.quitDriver()`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Áp dụng `ThreadLocal<WebDriver>` vào `DriverFactory.java` và kết nối với `BaseTest.java` + `ScreenshotListener.java`.
- Kiểm chứng lại bằng `mvn test` trên OpenJDK 17: biên dịch mượt mà, **47 / 47** Unit Test Controller chạy **Pass** (`0 Fail`, `0 Error`, `0 Skipped`).
- Bổ sung `testng-demo-fail.xml` + `ScreenshotDemoTest` để dễ dàng kiểm chứng lại tính năng chụp ảnh lỗi bất cứ lúc nào.
