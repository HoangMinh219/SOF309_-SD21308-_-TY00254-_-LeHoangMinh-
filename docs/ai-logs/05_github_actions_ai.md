# Nhật ký AI: Cấu hình CI/CD GitHub Actions chạy Unit Test & Selenium Headless (Tuần 5 - Y5)

## 1. Ngữ cảnh & Mục tiêu
- Nâng cấp workflow `.github/workflows/test.yml` từ chỉ chạy Unit Test lên pipeline 2 job hoàn chỉnh:
  - **Job 1 (`unit-test`):** Chạy toàn bộ 25 class JUnit 5 Controller Test (`mvn -B clean test`) và upload `junit-reports`.
  - **Job 2 (`ui-test`):** Khởi tạo MySQL 8, nạp `database/polycoffee.sql`, tạo `db.properties`, build `polycoffee.war`, cài & chạy Tomcat 11, thực thi `mvn -B test -Pui` với Chrome Headless và upload `test-execution-results` (`target/surefire-reports/`, `screenshots/`, `tomcat/logs/`).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy nâng cấp `.github/workflows/test.yml` cho dự án PolyCoffee (WAR tên `polycoffee.war`, context path `/polycoffee`, đọc cấu hình DB từ `src/main/resources/db.properties`) để có 2 job `unit-test` và `ui-test` chạy MySQL 8 + Tomcat 11 + TestNG Selenium Chrome Headless trên `ubuntu-latest`, rồi upload báo cáo và thư mục `screenshots/` lên Artifacts."

## 3. Kết quả do AI sinh ra (Raw Output)
- AI sinh file `.github/workflows/test.yml` gồm 2 job nối tiếp bằng `needs: unit-test`:
  - `services.mysql` dùng image `mysql:8.0` kèm `health-cmd` đợi MySQL sẵn sàng.
  - Bước nạp dữ liệu `mysql ... < database/polycoffee.sql` và sinh `src/main/resources/db.properties` trỏ về `127.0.0.1:3306/polycoffee`.
  - Tải Tomcat 11.0.29 từ Maven Central, kiểm tra checksum SHA-512, deploy `target/polycoffee.war`, chờ HTTP 200 tại `http://localhost:8080/polycoffee/login`.
  - Chạy `mvn -B test -Pui` (tự bật headless nhờ `CI=true`) và upload artifact bằng `actions/upload-artifact@v4` với `if: always()`.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Kiểm tra & điều chỉnh:**
  - Cập nhật `TestConfig.java` tự nhận biến môi trường `CI` để bật `HEADLESS = true` mà không cần truyền thêm `-Dheadless=true`.
  - Bổ sung cờ `--no-sandbox` và `--disable-dev-shm-usage` trong `DriverFactory.java` để Chrome chạy ổn định trên container Ubuntu của GitHub Actions.
  - Đảm bảo `src/main/resources/db.properties` chỉ được tạo tạm trong runner CI (vẫn giữ gitignore ở local để không lộ mật khẩu máy cá nhân).
