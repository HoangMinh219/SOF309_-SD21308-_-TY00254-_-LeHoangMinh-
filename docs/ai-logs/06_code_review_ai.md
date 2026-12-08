# Nhật ký AI: Code Review, Chuẩn hóa Tài liệu & Tối ưu Mã nguồn Test (Tuần 6 - Y6)

## 1. Ngữ cảnh & Mục tiêu
- Rà soát toàn bộ mã nguồn kiểm thử (JUnit 5 Controller, TestNG, Selenium POM), chuẩn hóa tài liệu `docs/TEST_CASES.md` (dịch tiêu đề cột sang tiếng Việt, phân rõ cột `Công cụ` cho từng Test Case) và tổng hợp báo cáo bảo vệ `docs/ReportSof309.md` theo đúng ma trận 3×3 của Giảng viên.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy rà soát toàn bộ project kiểm thử PolyCoffee (JUnit 5, TestNG, Selenium POM, CI/CD) đối chiếu với rubric Y1–Y6 trong `README.md`, chỉ ra các điểm thiếu hoặc cần tối ưu, chuẩn hóa bảng `docs/TEST_CASES.md` theo tiếng Việt kèm phân loại công cụ và tạo báo cáo tổng hợp `docs/ReportSof309.md`."

## 3. Kết quả do AI sinh ra (Raw Output)
- **Các điểm AI phát hiện cần bổ sung/tối ưu:**
  1. Trước khi nâng cấp, toàn bộ UI test chạy bằng JUnit 5 `@Tag("ui")`, thiếu bộ TestNG (`testng.xml`, `groups`, `@DataProvider`, `dependsOnMethods`, `ITestListener`).
  2. File `docs/TEST_CASES.md` dùng tiêu đề cột tiếng Anh và chưa có cột phân loại `Công cụ` (`JUnit`, `TestNG + Selenium`, `JUnit + TestNG + Selenium`).
  3. Cần đồng bộ thứ tự tham số `assertEquals(actual, expected)` khi chuyển các UI test từ JUnit 5 sang TestNG.
  4. Thiếu các file nhật ký AI `03` đến `06` trong `docs/ai-logs/`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Hoàn thiện toàn bộ phần TestNG (Y4-P2): `testng.xml`, `testng-demo-fail.xml`, `ScreenshotListener`, `@DataProvider("loginAccounts")`, `dependsOnMethods` cho chuỗi CRUD Loại đồ uống.
- Chỉnh đúng thứ tự `assertEquals(actual, expected)` theo chuẩn `org.testng.Assert` ở cả 4 class `LoginTest`, `RegisterTest`, `CrudTest`, `ScreenshotDemoTest`.
- Chuẩn hóa hoàn toàn tiếng Việt và cột `Công cụ` trong `docs/TEST_CASES.md`, đồng bộ số liệu sang `docs/ReportSof309.md`.
- Chạy kiểm chứng biên dịch và Unit Test (`mvn test` – JDK 17): **47 / 47 Pass, 0 Fail**.
