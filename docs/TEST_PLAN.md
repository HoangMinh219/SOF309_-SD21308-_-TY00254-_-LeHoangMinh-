# TEST PLAN - POLYCOFFEE

> Kế hoạch kiểm thử cho website PolyCoffee (Servlet/JSP, JDBC, MySQL). Đặc tả chức năng: [`SPECIFICATIONS.md`](SPECIFICATIONS.md). Danh sách test case: [`TEST_CASES.md`](TEST_CASES.md).

| Mục | Nội dung |
|---|---|
| Dự án | PolyCoffee, hệ thống quản lý bán nước uống |
| Phiên bản kiểm thử | 1.0.0 (`polycoffee.war`) |
| Người thực hiện | Lê Hoàng Minh (đồng thời là lập trình viên và kiểm thử viên) |
| Mức kiểm thử | Unit test cho Controller, Service, Filter, Util; kiểm thử thủ công cho giao diện |

## 1. Giới thiệu và mục tiêu kiểm thử

Hệ thống phục vụ ba nhóm người dùng: khách hàng xem thực đơn, nhân viên bán hàng, quản lý vận hành quán. Đợt kiểm thử này nhằm:

1. Xác nhận các yêu cầu của Assignment được đáp ứng: **Y1** đăng nhập / đăng xuất, **Y2** phân quyền quản lý và nhân viên, **Y3** CRUD các thực thể chính, **Y4** validate dữ liệu.
2. Phát hiện lỗi sớm ở nghiệp vụ dễ sai: tính tiền, trạng thái hóa đơn, phân trang, ràng buộc xóa, cấp lại mật khẩu, thống kê theo khoảng thời gian.
3. Bảo đảm dữ liệu đầu vào sai được từ chối bằng thông báo rõ ràng, không gây lỗi 500.
4. Tạo bộ test tự động chạy lại được bằng `mvn test` để kiểm thử hồi quy mỗi khi sửa code.

## 2. Phạm vi kiểm thử

### 2.1. Trong phạm vi

| Mô-đun | Chức năng được kiểm thử | Thư mục test | Số TC |
|---|---|---|---:|
| Xác thực | Đăng nhập, đăng xuất, đổi mật khẩu, tài khoản bị khóa | `auth/` | 9 |
| Phân quyền | `AuthFilter` (đăng nhập, vùng `/manager/*`), `Utf8Filter` | `filter/` | 5 |
| Trang chủ | Thực đơn cho khách | `home/` | 2 |
| Loại đồ uống | CRUD, trùng tên, ràng buộc xóa | `category/` | 8 |
| Đồ uống | CRUD, tìm kiếm tên / loại / trạng thái, phân trang 10 dòng, ràng buộc xóa | `drink/` | 9 |
| Nhân viên | CRUD, tìm kiếm, phân trang, cấp lại mật khẩu qua email, ràng buộc xóa | `staff/` | 9 |
| Phiếu bán hàng | Tạo, thêm / sửa / xóa đồ uống, thanh toán, hủy, chỉ sửa phiếu đang xử lý, chỉ xem phiếu của mình | `bill/` | 14 |
| Quản lý hóa đơn | Danh sách phân trang, hủy đơn, quyền quản lý | `billmanage/` | 6 |
| Thống kê | Top 5 bán chạy, doanh thu theo khoảng thời gian | `stats/` | 6 |
| Tiện ích | `ParamUtil`, `AuthUtil`, `PasswordUtil`, `Page` | `util/` | 5 |
| **Tổng** | | | **73** |

Kiểm thử thủ công bổ sung (chạy trên Tomcat, xem mục 5.3): giao diện JSP, validate phía client (`required`, `maxlength`, `min`, `max`, `type=email`), hiển thị tiếng Việt, biểu đồ doanh thu, tải ảnh đồ uống.

### 2.2. Ngoài phạm vi

| Hạng mục | Lý do |
|---|---|
| Lớp `JdbcUtil` và câu lệnh SQL trong DAO | Cần MySQL thật; chỉ kiểm tra gián tiếp khi chạy thủ công. DAO được giả lập trong unit test |
| Gửi email thật qua SMTP (`SmtpMailSender`) | Phụ thuộc dịch vụ ngoài; test dùng `MailSender` giả lập |
| Lưu file ảnh lên đĩa (`FileUtil.saveImage`) | Phụ thuộc container và hệ thống file; kiểm thử thủ công |
| Hiệu năng tải lớn, kiểm thử xâm nhập chuyên sâu | Quy mô bài tập môn học; chỉ rà soát bảo mật cơ bản ở mục 7 |
| Tương thích nhiều trình duyệt / thiết bị | Chỉ thử trên Chrome (máy tính) và chế độ responsive |
| Thanh toán trực tuyến, quên mật khẩu tự phục vụ | Hệ thống không có các chức năng này |
| TestNG, CI/CD cho test UI | Thuộc các tuần sau của lộ trình (Selenium POM cơ bản đã làm ở Tuần 3, xem `SELENIUM_UI_TEST.md`) |

## 3. Phân tích rủi ro

| # | Rủi ro | Ảnh hưởng | Mức | Biện pháp giảm thiểu |
|---|---|---|---|---|
| R1 | Tính sai tiền (giảm giá, làm tròn, cộng dồn số lượng), thống kê lệch | Sai doanh thu, ảnh hưởng nghiệp vụ trực tiếp | Cao | Test giá trị biên cho giá, giảm giá, số lượng (TC_DRINK_06, TC_BILL_03..05, TC_STATS_05); lưu giá vào chi tiết hóa đơn |
| R2 | Phân quyền hở: nhân viên vào `/manager/*` hoặc xem phiếu người khác | Lộ dữ liệu, thao tác trái quyền | Cao | TC_FILTER_01..04, TC_BILL_13, TC_BILLM_03 |
| R3 | Sửa hoặc xóa dữ liệu đã chốt (phiếu đã thanh toán, đồ uống đã bán, nhân viên có hóa đơn) | Mất toàn vẹn dữ liệu, lỗi khóa ngoại | Cao | TC_BILL_12, TC_CAT_07, TC_DRINK_08, TC_STAFF_05 |
| R4 | Cấp lại mật khẩu: đổi mật khẩu nhưng gửi mail lỗi khiến nhân viên bị khóa tài khoản | Nhân viên không đăng nhập được | Trung bình | TC_STAFF_07, TC_STAFF_08 (gửi mail trước, đổi mật khẩu sau) |
| R5 | Thiếu thời gian, phụ thuộc môi trường (MySQL, Tomcat, SMTP) làm trễ tiến độ | Trễ lịch kiểm thử | Trung bình | Test chạy không cần MySQL/Tomcat/SMTP nhờ Mockito; kiểm thử thủ công rút gọn thành danh sách kiểm tra ngắn |
| R6 | Dữ liệu nhập sai định dạng (số, ngày, email) gây lỗi 500 | Trải nghiệm kém, lộ lỗi hệ thống | Trung bình | Dùng `ParamUtil` không ném lỗi; TC_UTIL_01..02, TC_STATS_04, TC_DRINK_03 |
| R7 | Môi trường build: Lombok không chạy trên JDK mới | Không biên dịch được | Thấp (đã xử lý) | Khai báo `annotationProcessorPaths` trong `pom.xml`; build và test bằng JDK 17 (xem BUG-001) |

## 4. Phương pháp tiếp cận

| Thành phần | Phương pháp | Công cụ |
|---|---|---|
| Controller, Service, Filter, Util | **Automation** (unit test), chạy mỗi lần thay đổi code | JUnit 5, Mockito |
| Giao diện JSP, luồng nghiệp vụ end-to-end | **Manual** trên Tomcat với CSDL mẫu | Trình duyệt Chrome, `curl` |
| Thiết kế test case | Phân vùng tương đương, phân tích giá trị biên, bảng quyết định cho phân quyền | Bảng trong `TEST_CASES.md` |
| Kỹ thuật JUnit 5 | `@ParameterizedTest` + `@CsvSource` (dữ liệu biên), `assertThrows` (ngoại lệ nghiệp vụ), `@Timeout` (không treo), `@RepeatedTest` (mật khẩu ngẫu nhiên), `ArgumentCaptor` (kiểm tra dữ liệu ghi xuống DAO) | |

**Kiểm thử theo lớp.** Controller test dùng request/response giả lập và Service giả lập để kiểm tra: tham số được đọc đúng, Service được gọi đúng tham số, kết quả là forward, redirect hoặc `sendError` đúng. Service test dùng DAO giả lập để kiểm tra nghiệp vụ và validate. Cách chia này khớp mô hình `Controller -> Service -> DAO` trong đặc tả.

## 5. Chiến lược kiểm thử

### 5.1. Thứ tự ưu tiên

1. **Ưu tiên cao (kiểm thử trước):** đăng nhập và phân quyền; phiếu bán hàng và thanh toán; ràng buộc xóa; thống kê doanh thu.
2. **Ưu tiên trung bình:** CRUD loại đồ uống, đồ uống, nhân viên; tìm kiếm và phân trang; cấp lại mật khẩu.
3. **Ưu tiên thấp:** trang chủ, `Utf8Filter`, tiện ích.

### 5.2. Nguyên tắc viết test case

* Mỗi test case kiểm tra **một mục tiêu**, độc lập với test case khác, có Expected result đo được.
* Mỗi mô-đun có cả **Happy path** (35 TC), **Invalid / Exception** (22 TC) và **giá trị biên** (16 TC), để không chỉ test đường đi đúng.
* Dữ liệu biên chọn tại ranh giới và sát ranh giới: tên 100/101 ký tự, giá 0/1/10.000.000/10.000.001, giảm giá -0,01/0/1/1,01, mật khẩu 5/6/50/51 ký tự, số lượng 0/1, trang 0/1/cuối/vượt cuối.

### 5.3. Kiểm thử thủ công (danh sách kiểm tra)

| # | Việc cần kiểm tra |
|---|---|
| M1 | Đăng nhập bằng tài khoản quản lý và nhân viên; nhân viên vào `/manager/bills` nhận trang lỗi 403 |
| M2 | Tạo phiếu, thêm đồ uống, đổi số lượng, thanh toán; phiếu đã thanh toán không còn nút sửa |
| M3 | Thêm đồ uống có tải ảnh; ảnh hiển thị ở danh sách và trang chủ |
| M4 | Bỏ trống ô bắt buộc / nhập quá độ dài ở các form: trình duyệt chặn trước khi gửi (validate client) |
| M5 | Tìm kiếm đồ uống và nhân viên kết hợp nhiều tiêu chí, chuyển trang vẫn giữ bộ lọc |
| M6 | Thống kê top 5 và doanh thu theo khoảng ngày; biểu đồ cột hiển thị; chọn `from` sau `to` hiện thông báo lỗi |
| M7 | Giao diện dùng được ở độ rộng điện thoại (khoảng 375 px) |

## 6. Nguồn lực và môi trường

### 6.1. Nhân sự

| Vai trò | Người | Nhiệm vụ |
|---|---|---|
| Kiểm thử viên + lập trình viên | Lê Hoàng Minh | Viết đặc tả, test plan, test case; viết test tự động; chạy, ghi nhận và sửa lỗi |
| Giảng viên | Theo lớp SD21308 | Duyệt tài liệu, nghiệm thu |

### 6.2. Môi trường

| Hạng mục | Cấu hình |
|---|---|
| Hệ điều hành | macOS |
| JDK | **17** (Microsoft OpenJDK 17.0.21). Build và test đều chạy bằng JDK 17 |
| Build | Maven 3.x, `maven-surefire-plugin 3.2.5` |
| CSDL | MySQL 8, tạo từ `database/polycoffee.sql` (4 tài khoản, 12 đồ uống, 32 hóa đơn mẫu) |
| Máy chủ ứng dụng | Apache Tomcat 11 (kiểm thử thủ công) |
| Trình duyệt | Google Chrome |

### 6.3. Công cụ

JUnit Jupiter 5.10.2, Mockito 5.17.0, Maven Surefire (báo cáo `target/surefire-reports/`), `curl` (thử nhanh HTTP), `mysql` client (nạp dữ liệu mẫu).

### 6.4. Dữ liệu kiểm thử

Dữ liệu mẫu cố định trong `database/polycoffee.sql`: quản lý `manager@polycoffee.com`; nhân viên `staff1@`, `staff2@`; nhân viên bị khóa `staff3@`; mật khẩu chung `123456`. Unit test tự dựng dữ liệu trong mã, không dùng CSDL.

## 7. Chiến lược kiểm tra bảo mật cơ bản

* Phân quyền: kiểm tra từng vùng URL với ba trạng thái (chưa đăng nhập, nhân viên, quản lý), xem bảng quyết định trong `SPECIFICATIONS.md` mục 5.
* Mật khẩu: không lưu thô (TC_AUTH_08, TC_STAFF_03, TC_STAFF_07); thông báo đăng nhập sai không tiết lộ email có tồn tại (TC_AUTH_03).
* SQL injection: mọi truy vấn dùng `PreparedStatement` (rà soát mã nguồn).
* XSS: JSP dùng `c:out` cho dữ liệu người dùng nhập (rà soát mã nguồn).

## 8. Lịch trình

| Giai đoạn | Công việc | Sản phẩm |
|---|---|---|
| **Tuần 1** | Dựng project chạy được trên JDK 17; viết đặc tả, test plan, test case | `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md` |
| **Tuần 2** | Viết unit test theo thư mục từng mô-đun, mỗi test case một file mang đúng ID; chạy `mvn test` | `src/test/java/com/polycoffee/<mô-đun>/TC_*Test.java`, kết quả Pass |
| Sau tuần 2 | Kiểm thử thủ công mục 5.3, cập nhật cột Actual result, ghi lỗi vào mục 10 | Báo cáo kiểm thử |

Phụ thuộc: test case (tuần 1) phải xong và được duyệt trước khi viết mã test (tuần 2); CSDL mẫu phải nạp được trước khi kiểm thử thủ công.

## 9. Tiêu chí kết thúc kiểm thử

Đợt kiểm thử kết thúc khi **tất cả** điều kiện sau đúng:

1. 100% test case trong `TEST_CASES.md` đã có file test và đã chạy.
2. `mvn test` báo **BUILD SUCCESS**, tỉ lệ Pass là 100%, không có Failure hay Error.
3. Mỗi yêu cầu Y1, Y2, Y3, Y4 có ít nhất một test case Pass (bảng truy vết ở `TEST_CASES.md` mục 5).
4. Không còn lỗi mức **Critical** hoặc **Major** ở trạng thái mở; lỗi **Minor** còn lại được ghi nhận và có kế hoạch xử lý.
5. Danh sách kiểm tra thủ công M1 đến M7 đã chạy, không có lỗi chặn.

**Tiêu chí tạm dừng:** build không biên dịch được, hoặc CSDL mẫu không nạp được. **Tiêu chí chạy lại:** sau khi sửa lỗi, chạy lại toàn bộ `mvn test` (kiểm thử hồi quy).

## 10. Quản lý lỗi

### 10.1. Mức độ nghiêm trọng

| Severity | Mô tả | Ví dụ |
|---|---|---|
| Critical | Hệ thống không chạy được hoặc mất / sai dữ liệu nghiêm trọng | Không biên dịch được; tính sai tiền hóa đơn |
| Major | Một chức năng chính sai, không có cách tránh | Nhân viên vào được `/manager/*` |
| Minor | Sai nhỏ, có cách tránh | Thông báo lỗi sai nội dung |
| Trivial | Giao diện, chính tả | Lệch căn lề |

### 10.2. Vòng đời lỗi

`New` (tester ghi nhận) -> `In Progress` (lập trình viên nhận và sửa; nếu không phải lỗi thì `Rejected`) -> `Fixed` (đã sửa, build mới) -> `Retest` (tester chạy lại đúng các bước tái hiện và test hồi quy liên quan) -> `Closed` nếu đạt; nếu còn lỗi thì quay lại `In Progress` (`Reopened`). Một lỗi chỉ được chấp nhận khi lập trình viên thừa nhận.

### 10.3. Mẫu báo cáo lỗi

| Trường | Nội dung |
|---|---|
| Bug ID | BUG-xxx |
| Mô tả | Tóm tắt lỗi |
| Steps to Reproduce | Các bước tái hiện |
| Expected result / Actual result | Mong đợi / thực tế |
| Severity / Priority | Mức nghiêm trọng / ưu tiên sửa |
| Test case liên quan | ID trong `TEST_CASES.md` |
| Trạng thái | New / In Progress / Fixed / Retest / Closed |

### 10.4. Lỗi đã ghi nhận trong quá trình dựng project

| Bug ID | Mô tả | Steps to Reproduce | Expected / Actual | Severity | Trạng thái |
|---|---|---|---|---|---|
| BUG-001 | Không biên dịch được: Lombok không sinh getter/setter khi build bằng JDK 27 | 1. `mvn compile` với JAVA_HOME là JDK 27 | Expected: biên dịch thành công. Actual: hàng loạt lỗi `cannot find symbol getId()`, `setManager()`... vì JDK 23 trở lên không tự chạy annotation processor trên classpath | Critical | **Closed**: khai báo `annotationProcessorPaths` cho Lombok trong `pom.xml`; chuẩn hóa build bằng JDK 17 |
| BUG-002 | Entity không khớp cấu trúc bảng: `Category` có trường `active` trong khi bảng `categories` không có cột này | 1. Gọi `CategoryDAO.findAll()` theo bản cũ | Expected: trả danh sách loại. Actual: lỗi SQL `Unknown column 'active'` (vi phạm yêu cầu Lab 3 "mapping đúng với cấu trúc bảng") | Major | **Closed**: viết lại Entity theo đúng cột của bảng |

Lỗi mới phát hiện khi chạy test (tuần 2) và kiểm thử thủ công được thêm vào bảng này.

## 11. Sản phẩm bàn giao

`docs/SPECIFICATIONS.md`, `docs/TEST_PLAN.md`, `docs/TEST_CASES.md`; thư mục `src/test/java/com/polycoffee/` với 73 file test; báo cáo `target/surefire-reports/`; `docs/ai-logs/` (minh chứng dùng AI).
