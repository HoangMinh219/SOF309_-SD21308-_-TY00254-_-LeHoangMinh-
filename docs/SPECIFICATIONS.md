# ĐẶC TẢ DỰ ÁN POLYCOFFEE (SPECIFICATIONS)

> Tài liệu đặc tả dùng làm đầu vào cho [`TEST_PLAN.md`](TEST_PLAN.md) và [`TEST_CASES.md`](TEST_CASES.md). Nội dung bám theo yêu cầu khách hàng (Slide 1), Assignment JAV102 (Y1 đến Y4) và Lab 3 đến Lab 6.

## 1. TỔNG QUAN

* **Tên dự án:** PolyCoffee, website quản lý bán nước uống cho quán coffee.
* **Mục tiêu:** giúp nhân viên và quản lý bán hàng, quản lý quán nhanh chóng trên web (máy tính hoặc điện thoại); khách hàng xem được đồ uống kèm hình ảnh và giá.
* **Đối tượng sử dụng:**
  | Tác nhân | Quyền |
  |---|---|
  | Khách hàng | Xem trang chủ (đồ uống đang bán, hình ảnh, giá). Không cần đăng nhập. |
  | Nhân viên | Đăng nhập, đổi mật khẩu; tạo, sửa, thanh toán, hủy phiếu bán hàng chưa thanh toán; xem lịch sử phiếu do mình tạo. |
  | Quản lý | Mọi chức năng của nhân viên; quản lý loại đồ uống, đồ uống, nhân viên, hóa đơn; thống kê top 5 đồ uống bán chạy và doanh thu. |
* **Quy trình bán hàng:** khách gọi đồ uống, nhân viên ghi vào phiếu bán hàng (thêm, đổi số lượng, xóa đồ uống); khi khách trả tiền, nhân viên thanh toán để đóng phiếu; phiếu có thể bị hủy nếu chưa thanh toán.

## 2. CÔNG NGHỆ & CÁCH CHẠY

* **Ngôn ngữ / nền tảng:** Java 17, Jakarta EE: Servlet 6.1, JSP 4, JSTL 3 + EL. Không dùng Spring.
* **Máy chủ:** Apache Tomcat 11. Đóng gói Maven WAR: `target/polycoffee.war`.
* **Cơ sở dữ liệu:** MySQL 8, truy cập bằng JDBC thuần (`PreparedStatement`, `mysql-connector-j 9.1.0`).
* **Thư viện khác:** Lombok 1.18.44 (Entity, DTO); Angus Mail 2.0.3 (gửi mail cấp lại mật khẩu).
* **Kiểm thử:** JUnit 5.10 (`@ParameterizedTest`, `assertThrows`, `@Timeout`), Mockito 5.17 (giả lập request, response, Service, DAO).
* **Giao diện:** HTML5, CSS thuần (`webapp/css/style.css`), responsive; validate phía client bằng thuộc tính HTML5.

**Cách chạy local**

1. Cài JDK 17, Maven, MySQL 8, Tomcat 11.
2. Tạo CSDL: chạy `database/polycoffee.sql` (xóa và tạo lại 5 bảng, kèm dữ liệu mẫu).
3. Cấu hình: copy `src/main/resources/db.properties.example` thành `db.properties` rồi sửa `db.username`, `db.password`. (Gửi mail: copy `mail.properties.example` thành `mail.properties`.) Hai file này không được commit.
4. Build và chạy test: `mvn clean package` (dùng `mvn test` để chỉ chạy test). Deploy `target/polycoffee.war` lên Tomcat.
5. Mở `http://localhost:8080/polycoffee/home`. Tài khoản mẫu, mật khẩu `123456`:
   * Quản lý: `manager@polycoffee.com`
   * Nhân viên: `staff1@polycoffee.com`, `staff2@polycoffee.com`
   * Nhân viên bị khóa: `staff3@polycoffee.com`

## 3. KIẾN TRÚC & QUY TẮC CODE

* **Mô hình:** MVC + Service + DAO + Filter. Một Servlet cho mỗi nhóm chức năng.
* **Luồng bắt buộc:** `JSP <-> Controller (Servlet) -> Service -> DAO -> MySQL`.
  * Controller: đọc tham số bằng `ParamUtil`, gọi Service, forward JSP hoặc redirect. Không viết SQL, không chứa nghiệp vụ.
  * Service: nghiệp vụ và validate phía server, ném `ValidationException` (thông báo tiếng Việt), `NotFoundException`, `ForbiddenException`.
  * DAO: chỉ SQL qua `JdbcUtil`, luôn dùng `PreparedStatement`; lỗi SQL được bọc thành `DataAccessException`.
  * JSP (`WEB-INF/views`): chỉ hiển thị bằng JSTL/EL, dùng `c:out` để chống XSS.
* **Package** (`com.polycoffee`):
  | Package | Nội dung |
  |---|---|
  | `controller/<chức năng>` | `auth`, `home`, `category`, `drink`, `staff`, `bill` (nhân viên và quản lý), `stats` |
  | `service` | `AuthService`, `CategoryService`, `DrinkService`, `UserService`, `BillService`, `StatsService`, `MailSender` |
  | `DAO` | `CategoryDAO`, `DrinkDAO`, `UserDAO`, `BillDAO`, `BillDetailDAO`, `StatsDAO` |
  | `Entity` | `Category`, `Drink`, `User`, `Bill`, `BillDetail` (ánh xạ 1-1 với bảng) |
  | `dto`, `constant`, `exception` | `Page`, `BillSummary`, `BillLine`, `BillView`, `TopDrink`, `RevenuePoint`, `RevenueReport`; `BillStatus`; các ngoại lệ |
  | `filter` | `Utf8Filter`, `AuthFilter` |
  | `Util` | `JdbcUtil`, `AuthUtil`, `ParamUtil`, `FileUtil`, `PasswordUtil`, `ValidationUtil`, `WebUtil`, `RowMapper` |
* **Filter:** `Utf8Filter` (`/*`) đặt UTF-8; `AuthFilter` (`/*`) chặn theo vùng URL (mục 5).
* **Xác thực:** email + mật khẩu, mật khẩu băm SHA-256 (hex) lưu ở cột `password`; người dùng lưu trong `HttpSession` (khóa `user`), timeout 60 phút, cookie HttpOnly.
* **Thông báo:** thông báo thành công/lỗi sau redirect lưu trong session (`flash`, `flashError`), hiển thị một lần.

## 4. CƠ SỞ DỮ LIỆU (`database/polycoffee.sql`)

| Bảng | Cột chính | Ràng buộc |
|---|---|---|
| `categories` | `id`, `name` | `name` duy nhất |
| `users` | `id`, `fullname`, `email`, `password`, `manager`, `enabled` | `email` duy nhất; `manager`: 1 quản lý, 0 nhân viên; `enabled`: 1 hoạt động |
| `drinks` | `id`, `name`, `image`, `unit_price`, `discount`, `available`, `category_id` | `unit_price >= 0`; `discount` từ 0 đến 1; FK `category_id` |
| `bills` | `id`, `user_id`, `created_at`, `checkout_at`, `status` | `status` thuộc {0, 1, 2}; FK `user_id` |
| `bill_details` | `id`, `bill_id`, `drink_id`, `unit_price`, `discount`, `quantity` | `quantity > 0`; duy nhất (`bill_id`, `drink_id`); xóa hóa đơn thì xóa chi tiết (CASCADE) |

* **Trạng thái hóa đơn:** `0` Đang xử lý (OPEN), `1` Đã thanh toán (PAID), `2` Đã hủy (CANCELLED).
* `bill_details.unit_price`, `discount` lưu giá tại thời điểm bán; đổi giá đồ uống sau đó không làm đổi hóa đơn cũ.
* **Giá sau giảm** = `unit_price x (1 - discount)`, làm tròn đến đồng. **Thành tiền** dòng = giá sau giảm x số lượng. **Tổng tiền** hóa đơn = tổng thành tiền.

## 5. PHÂN QUYỀN (Y2)

| Vùng URL | Chưa đăng nhập | Nhân viên | Quản lý |
|---|---|---|---|
| `/`, `/home`, `/login`, `/logout`, `/css/*`, `/images/*` | Truy cập được | Truy cập được | Truy cập được |
| `/staff/*`, `/change-password` | Chuyển về `/login` (302) | Truy cập được | Truy cập được |
| `/manager/*` | Chuyển về `/login` (302) | **HTTP 403** | Truy cập được |

* Nhân viên chỉ xem và sửa phiếu bán hàng **của mình**; xem phiếu của người khác trả HTTP 403. Quản lý xem được mọi hóa đơn.
* Sau đăng nhập: quản lý vào `/manager/bills`, nhân viên vào `/staff/bills`.

## 6. DANH SÁCH MÀN HÌNH VÀ URL

| URL | Phương thức | Chức năng | View |
|---|---|---|---|
| `/home` (và `/`) | GET | Thực đơn cho khách | `home.jsp` |
| `/login` | GET, POST | Đăng nhập | `auth/login.jsp` |
| `/logout` | GET | Đăng xuất, hủy session | chuyển về `/login` |
| `/change-password` | GET, POST | Đổi mật khẩu của mình | `auth/change-password.jsp` |
| `/staff/bills` | GET | Danh sách phiếu của tôi (10 phiếu/trang), `?action=view&id=` xem và sửa phiếu | `staff/bill/list.jsp`, `detail.jsp` |
| `/staff/bills` | POST `action=` | `create`, `add`, `update`, `remove`, `pay`, `cancel` | chuyển về trang phiếu |
| `/manager/bills` | GET | Danh sách mọi hóa đơn (10/trang), `?action=view&id=` chi tiết | `manager/bill/list.jsp`, `detail.jsp` |
| `/manager/bills` | POST `action=cancel` | Hủy đơn hàng | chuyển về chi tiết |
| `/manager/categories` | GET | Danh sách; `?action=new`; `?action=edit&id=` | `manager/category/list.jsp`, `form.jsp` |
| `/manager/categories` | POST `action=save\|delete` | Thêm, sửa, xóa loại | |
| `/manager/drinks` | GET | Tìm kiếm + phân trang; `new`; `edit` | `manager/drink/list.jsp`, `form.jsp` |
| `/manager/drinks` | POST `action=save\|delete` | Thêm, sửa (kèm tải ảnh), xóa | |
| `/manager/staff` | GET | Tìm kiếm + phân trang; `new`; `edit` | `manager/staff/list.jsp`, `form.jsp` |
| `/manager/staff` | POST `action=save\|delete\|reset-password` | Thêm, sửa, xóa, cấp lại mật khẩu | |
| `/manager/stats/top-drinks` | GET `from`, `to` | Top 5 đồ uống bán chạy | `manager/stats/top-drinks.jsp` |
| `/manager/stats/revenue` | GET `from`, `to` | Doanh thu theo ngày, biểu đồ cột | `manager/stats/revenue.jsp` |

Hành động POST không hợp lệ trả HTTP 400; id không tồn tại trả HTTP 404; không đủ quyền trả HTTP 403.

## 7. ĐẶC TẢ CHỨC NĂNG VÀ QUY TẮC VALIDATE (Y4 phía server)

### 7.1. Đăng nhập (`AuthService.login`)

| Trường | Quy tắc | Thông báo |
|---|---|---|
| `email` | Bắt buộc; đúng định dạng email; tối đa 100 ký tự | "Email không được để trống" / "Email không đúng định dạng" |
| `password` | Bắt buộc | "Mật khẩu không được để trống" |
| Đối chiếu | Email không tồn tại hoặc sai mật khẩu cho **cùng một thông báo** | "Sai email hoặc mật khẩu" |
| Tài khoản | `enabled = 0` không được đăng nhập | "Tài khoản đã bị khóa, vui lòng liên hệ quản lý" |

Đăng nhập lỗi: ở lại trang `login.jsp`, giữ lại email đã nhập, hiện thông báo lỗi.

### 7.2. Đổi mật khẩu (`AuthService.changePassword`)

Mật khẩu hiện tại và mật khẩu mới: bắt buộc, 6 đến 50 ký tự. Xác nhận phải khớp mật khẩu mới ("Xác nhận mật khẩu không khớp"). Mật khẩu mới phải khác mật khẩu hiện tại. Mật khẩu hiện tại phải đúng ("Mật khẩu hiện tại không đúng"). Mật khẩu được băm SHA-256 trước khi lưu.

### 7.3. Loại đồ uống (`CategoryService`)

* `name`: bắt buộc, sau khi trim tối đa **100** ký tự, không trùng (không phân biệt hoa thường) -> `DuplicateException` "Tên loại đồ uống đã tồn tại".
* Xóa: chỉ xóa được loại **chưa có đồ uống nào** -> "Loại đồ uống đã có đồ uống, không thể xóa".

### 7.4. Đồ uống (`DrinkService`)

| Trường | Quy tắc |
|---|---|
| `name` | Bắt buộc, tối đa 100 ký tự |
| `unitPrice` | Số nguyên từ **1** đến **10.000.000** đồng ("Đơn giá phải từ 1 đến 10000000 đồng") |
| `discount` | Nhập trên form theo phần trăm 0 đến 100, lưu dạng tỉ lệ 0 đến 1 ("Giảm giá phải từ 0% đến 100%") |
| `categoryId` | Bắt buộc, loại phải tồn tại ("Loại đồ uống không tồn tại") |
| `available` | Đang bán (đánh dấu) hoặc ngừng bán |
| Ảnh | Tùy chọn; đuôi jpg, jpeg, png, gif, webp; tối đa 2 MB; lưu vào `webapp/images/` |

* **Xóa:** chỉ xóa được đồ uống **chưa từng được bán** (không có dòng `bill_details`) -> "Đồ uống đã được bán, không thể xóa (hãy chuyển sang ngừng bán)".
* **Tìm kiếm (Lab 5 - Bài 1):** theo tên (chứa chuỗi), loại, trạng thái; các tiêu chí kết hợp được; **10 đồ uống mỗi trang**. Số trang ngoài phạm vi được kẹp về trang hợp lệ gần nhất; tham số `page` không phải số thì dùng trang 1.

### 7.5. Nhân viên (`UserService`)

| Trường | Quy tắc |
|---|---|
| `fullname` | Bắt buộc, tối đa 100 ký tự |
| `email` | Bắt buộc, đúng định dạng, tối đa 100 ký tự, **duy nhất** ("Email đã được sử dụng") |
| `password` (chỉ khi thêm) | 6 đến 50 ký tự; lưu dạng SHA-256 |
| `enabled` | Hoạt động hoặc khóa |

* Màn hình chỉ làm việc với tài khoản nhân viên (`manager = 0`); thao tác lên tài khoản quản lý bị từ chối ("Không thể thao tác trên tài khoản quản lý"). Tài khoản tạo mới luôn là nhân viên.
* **Xóa:** chỉ xóa được nhân viên **chưa có hóa đơn** -> "Nhân viên đã có hóa đơn, không thể xóa (hãy khóa tài khoản)".
* **Tìm kiếm (Lab 5 - Bài 2):** theo tên, email, trạng thái; **10 nhân viên mỗi trang**.
* **Cấp lại mật khẩu (Lab 5 - Bài 3):** sinh mật khẩu ngẫu nhiên **8 ký tự** (chữ và số, bỏ ký tự dễ nhầm), gửi vào email nhân viên, sau đó lưu bản băm vào CSDL. Nếu gửi mail lỗi thì **không đổi mật khẩu** ("... mật khẩu chưa được đổi ...").

### 7.6. Phiếu bán hàng của nhân viên (`BillService`)

* **Tạo phiếu:** phiếu mới thuộc nhân viên đang đăng nhập, trạng thái Đang xử lý.
* **Thêm đồ uống:** số lượng >= 1 ("Số lượng phải lớn hơn 0"); đồ uống phải tồn tại và đang bán ("... đã ngừng bán"); thêm lại đồ uống đã có thì **cộng dồn số lượng** (không tạo dòng trùng); giá và giảm giá được chụp lại vào dòng chi tiết.
* **Sửa số lượng / xóa dòng:** dòng phải tồn tại trong phiếu, nếu không trả 404.
* **Thanh toán:** phiếu phải có ít nhất 1 dòng ("Hóa đơn chưa có đồ uống nào"); chuyển sang Đã thanh toán và ghi `checkout_at`.
* **Hủy:** chỉ hủy được phiếu Đang xử lý.
* **Chỉ sửa được phiếu Đang xử lý:** phiếu đã thanh toán hoặc đã hủy báo "không thể chỉnh sửa" với mọi thao tác thêm, sửa, xóa, thanh toán, hủy.
* **Lịch sử:** danh sách phiếu của mình, mới nhất trước, 10 phiếu mỗi trang; xem được chi tiết.

### 7.7. Quản lý hóa đơn (Lab 6 - Bài 1)

* Danh sách **tất cả** hóa đơn, mới nhất trước, **10 hóa đơn mỗi trang**, kèm tên nhân viên, ngày tạo, trạng thái, tổng tiền.
* Chi tiết: danh sách đồ uống, số lượng, đơn giá, giảm giá, thành tiền, tổng tiền, trạng thái, tên nhân viên tạo đơn, ngày tạo.
* **Hủy đơn hàng:** hủy được hóa đơn Đang xử lý hoặc Đã thanh toán; hóa đơn đã hủy báo "Hóa đơn đã được hủy trước đó". Nhân viên gọi chức năng của quản lý bị từ chối.

### 7.8. Thống kê (Lab 6 - Bài 2, 3)

* **Chỉ tính hóa đơn Đã thanh toán**, theo ngày thanh toán (`checkout_at`), trong khoảng `from` đến `to` (gồm cả hai đầu). Định dạng ngày `yyyy-MM-dd`.
* Mặc định khi không truyền: 30 ngày gần nhất (từ hôm nay trừ 29 ngày đến hôm nay).
* `from` phải trước hoặc bằng `to` ("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc"). Ngày sai định dạng: hiện "Ngày không hợp lệ ..." trên trang, không lỗi 500.
* **Top 5:** 5 đồ uống có tổng số lượng bán lớn nhất (đồng hạng thì xét doanh thu), kèm số lượng và doanh thu.
* **Doanh thu:** theo từng ngày, **ngày không có đơn được bù bằng 0** để biểu đồ liên tục; hiển thị tổng doanh thu, tổng số hóa đơn và biểu đồ cột (chiều cao theo tỉ lệ so với ngày cao nhất).

### 7.9. Trang chủ cho khách

Liệt kê các đồ uống **đang bán** theo từng loại, gồm ảnh, tên, giá (hiện giá gạch ngang và giá sau giảm nếu có giảm giá).

## 8. YÊU CẦU PHI CHỨC NĂNG

* **Tiếng Việt:** hiển thị đúng dấu ở mọi trang (UTF-8 qua `Utf8Filter`, `charset=UTF-8`).
* **Bảo mật:** `PreparedStatement` chống SQL injection; `c:out` chống XSS; không lưu mật khẩu thô; đổi session ID sau đăng nhập (`changeSessionId`); cookie session HttpOnly; file cấu hình chứa mật khẩu không commit.
* **Giao diện:** dùng được trên máy tính và điện thoại (bảng cuộn ngang, lưới thực đơn tự co).
* **Hiệu năng:** mỗi trang danh sách chỉ nạp tối đa 10 bản ghi.

## 9. QUY ƯỚC KIỂM THỬ

* **Thư mục test:** `src/test/java/com/polycoffee/<thư-mục-chức-năng>/`, thư mục: `auth`, `filter`, `home`, `category`, `drink`, `staff`, `bill`, `billmanage`, `stats`, `util`.
* **Tên file:** `<TestCaseID>_<MôTả>Test.java`, ví dụ `TC_AUTH_01_LoginManagerSuccessTest.java`. Mỗi file ứng với đúng một ID trong [`TEST_CASES.md`](TEST_CASES.md).
* **Cách test:** unit test với JUnit 5 + Mockito; không phụ thuộc MySQL và Tomcat. Gọi `controller.service(req, resp)` với request giả lập.
* **Lệnh:** `mvn test` (toàn bộ) hoặc `mvn test -Dtest='TC_AUTH_*'` (theo mô-đun).
* **Minh chứng AI:** prompt và kết quả ghi trong `docs/ai-logs/`.
