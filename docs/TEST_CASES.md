# TEST CASES - PolyCoffee

> Bộ test case **Unit Test cho Controller** (lộ trình tuần 2) của website PolyCoffee (Servlet/JSP + JDBC + MySQL). Viết theo cấu trúc của Slide 7: **Test case ID, Unit to test, Assumptions, Test data, Steps to be executed, Expected result, Actual result, Comments**.
> Đi kèm [`SPECIFICATIONS.md`](SPECIFICATIONS.md) (đặc tả) và [`TEST_PLAN.md`](TEST_PLAN.md) (kế hoạch kiểm thử).

## 1. Quy ước

* **ID:** `TC_<MÔ-ĐUN>_<SỐ>`. Mỗi ID ứng với **đúng một file test JUnit 5** cùng tên, nằm trong thư mục cha của mô-đun: `src/test/java/com/polycoffee/controllers/<thư-mục>/TC_..._ControllerTest.java`. Tên lớp kết thúc bằng `ControllerTest` nên chạy được bằng `mvn test -Dtest=*ControllerTest`.
* **Loại:** `HP` = Happy path (đường đi đúng); `EX` = Invalid / Exception (dữ liệu hoặc nghiệp vụ sai, hệ thống phải từ chối); `BV` = kiểm thử giá trị biên.
* **Kỹ thuật thiết kế:** Phân vùng tương đương (Equivalence Partitioning) và Phân tích giá trị biên (Boundary Value Analysis).
* **Mức kiểm thử:** Unit test Controller với `HttpServletRequest/Response` giả lập (Mockito, lớp `support/Web.java`). Đa số test giả lập luôn Service; các test kiểm tra biên của Form (`TC_AUTH_03`, `TC_CAT_04`) dùng Service thật và chỉ giả lập DAO, để kiểm tra đường đi Form -> Controller -> Service. Test chạy được khi không có Tomcat và MySQL.
* **Actual result:** `Pass` / `Fail` ghi theo kết quả chạy `mvn test` (xem mục 4).
* Thông báo lỗi trong cột Expected result là nội dung chính; test kiểm tra loại ngoại lệ và đoạn nội dung nêu trong dấu ngoặc kép.
* Đường dẫn redirect viết với context path `/polycoffee` (giá trị giả lập trong test).

## 2. Thống kê

| Thư mục test | Mô-đun | Số TC | HP | EX | BV |
|---|---|---:|---:|---:|---:|
| `auth/` | Đăng nhập / đăng xuất (Y1, Y2) | 4 | 3 | 0 | 1 |
| `home/` | Trang chủ cho khách hàng | 2 | 1 | 0 | 1 |
| `category/` | Quản lý loại đồ uống (Lab 4 - Bài 4) | 4 | 2 | 1 | 1 |
| `drink/` | Quản lý đồ uống, tìm kiếm và phân trang (Lab 5 - Bài 1) | 4 | 3 | 0 | 1 |
| `staff/` | Quản lý nhân viên (Lab 5 - Bài 2) | 2 | 2 | 0 | 0 |
| `bill/` | Phiếu bán hàng của nhân viên (Slide 1 - Nhân viên) | 3 | 2 | 1 | 0 |
| `billmanage/` | Quản lý hóa đơn phía quản lý (Lab 6 - Bài 1) | 2 | 2 | 0 | 0 |
| `stats/` | Thống kê top 5 và doanh thu (Lab 6 - Bài 2, 3) | 4 | 2 | 0 | 2 |
| **Tổng** | | **25** | **17** | **2** | **6** |

## 3. Chi tiết test case

### 3.1. Đăng nhập / đăng xuất (Y1, Y2)

*Thư mục: `src/test/java/com/polycoffee/controllers/auth/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_AUTH_01** | AuthController.doPost (/login) | AuthService (mock) trả về User quản lý | email=manager@polycoffee.com, password=123456, User(id=1, manager=true, enabled=true) | 1. Mock request POST /login với email, password.<br>2. Gọi controller.service(req, resp). | Session lưu user (attribute `user`); redirect tới `/polycoffee/manager/bills`; không forward. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y1, Y2. File: `controllers/auth/TC_AUTH_01_LoginManagerSuccessControllerTest.java` |
| **TC_AUTH_02** | AuthController.doPost (/login) | AuthService (mock) trả về User nhân viên | email=staff1@polycoffee.com, password=123456, User(id=2, manager=false) | 1. Mock request POST /login.<br>2. Gọi controller.service(req, resp). | Redirect tới `/polycoffee/staff/bills`; user được lưu vào session. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y1, Y2. File: `controllers/auth/TC_AUTH_02_LoginStaffSuccessControllerTest.java` |
| **TC_AUTH_03** | AuthController.doPost (/login) + AuthService thật | UserDAO (mock): manager@polycoffee.com đang hoạt động, staff3@polycoffee.com bị khóa (mật khẩu đúng của cả hai là 123456), email khác không tồn tại | (email, mật khẩu): (rỗng, 123456); (abc, 123456); (manager@polycoffee.com, rỗng); (manager@polycoffee.com, sai-mat-khau); (nobody@polycoffee.com, 123456); (staff3@polycoffee.com, 123456) | 1. Mock request POST /login với từng bộ dữ liệu.<br>2. Gọi controller.service(req, resp). | Forward tới `/WEB-INF/views/auth/login.jsp`; attribute `error` chứa lần lượt: "Email không được để trống", "Email không đúng định dạng", "Mật khẩu không được để trống", "Sai email hoặc mật khẩu" (sai mật khẩu và email lạ cho cùng thông báo), "Tài khoản đã bị khóa"; attribute `email` giữ email đã nhập; session không có `user`; không redirect. Mỗi bộ chạy dưới 2 giây. | Pass | Loại: BV (Giá trị biên). Kỹ thuật: @ParameterizedTest + @CsvSource (biên Form), @Timeout. Yêu cầu: Y1, Y4. File: `controllers/auth/TC_AUTH_03_LoginFailureForwardControllerTest.java` |
| **TC_AUTH_04** | AuthController.doGet (/logout) | Đã đăng nhập, session tồn tại | Session chứa user quản lý | 1. Mock request GET /logout.<br>2. Gọi controller.service(req, resp). | session.invalidate() được gọi đúng 1 lần; redirect tới `/polycoffee/login`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y1. File: `controllers/auth/TC_AUTH_04_LogoutInvalidatesSessionControllerTest.java` |

### 3.2. Trang chủ cho khách hàng

*Thư mục: `src/test/java/com/polycoffee/controllers/home/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_HOME_01** | HomeController.doGet (/home) | DrinkService (mock) trả 3 đồ uống đang bán; CategoryService (mock) trả 2 loại | Không cần đăng nhập | 1. Mock request GET /home.<br>2. Gọi controller.service(req, resp). | Request có attribute `drinks` (3 phần tử) và `categories` (2 phần tử); forward tới `/WEB-INF/views/home.jsp`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Slide 1 - Khách hàng. File: `controllers/home/TC_HOME_01_ShowDrinksControllerTest.java` |
| **TC_HOME_02** | HomeController.doGet (/home) | DrinkService và CategoryService (mock) trả danh sách rỗng | Danh sách rỗng | 1. Mock request GET /home.<br>2. Gọi controller.service(req, resp). | Vẫn forward tới home.jsp, attribute `drinks` là danh sách rỗng (không phải null), không ném lỗi. | Pass | Loại: BV (Giá trị biên). Kỹ thuật: Giá trị biên (danh sách rỗng). Yêu cầu: Slide 1 - Khách hàng. File: `controllers/home/TC_HOME_02_NoDrinksControllerTest.java` |

### 3.3. Quản lý loại đồ uống (Lab 4 - Bài 4)

*Thư mục: `src/test/java/com/polycoffee/controllers/category/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_CAT_01** | CategoryController.doGet (/manager/categories) | CategoryService (mock) trả 4 loại | Không có tham số action | 1. Mock request GET /manager/categories.<br>2. Gọi controller.service. | Attribute `categories` có 4 phần tử; forward tới `/WEB-INF/views/manager/category/list.jsp`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y3. File: `controllers/category/TC_CAT_01_ListCategoriesControllerTest.java` |
| **TC_CAT_02** | CategoryController.doGet (?action=edit) | CategoryService.findById (mock) ném NotFoundException | action=edit, id=9999 | 1. Mock request GET ?action=edit&id=9999.<br>2. Gọi controller.service. | response.sendError(404, thông báo); không forward. | Pass | Loại: EX (Invalid / Exception). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y3. File: `controllers/category/TC_CAT_02_EditNotFoundControllerTest.java` |
| **TC_CAT_03** | CategoryController.doPost (action=save) | CategoryService (mock) không ném lỗi | action=save, id rỗng, name="Sinh tố"; trường hợp id=5 | 1. Mock request POST với dữ liệu trên.<br>2. Gọi controller.service. | categoryService.create("Sinh tố") được gọi đúng 1 lần (update không được gọi); có flash thông báo; redirect tới `/polycoffee/manager/categories`. Khi id=5 thì gọi update(5, "Sinh tố") thay vì create. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y3. File: `controllers/category/TC_CAT_03_CreateCategoryControllerTest.java` |
| **TC_CAT_04** | CategoryController.doPost (action=save) + CategoryService thật | CategoryDAO (mock): đã có loại "Cà phê" | name: " " (khoảng trắng); "a" lặp 101 lần; "Cà phê" (trùng); và "a" lặp 100 lần (biên hợp lệ) | 1. Mock request POST action=save với từng tên.<br>2. Gọi controller.service. | Tên rỗng / 101 ký tự / trùng: forward `/WEB-INF/views/manager/category/form.jsp`, attribute `error` chứa "không được để trống" / "tối đa 100 ký tự" / "đã tồn tại", không redirect, CategoryDAO.insert không được gọi. Tên 100 ký tự: CategoryDAO.insert được gọi và redirect tới `/polycoffee/manager/categories`. | Pass | Loại: BV (Giá trị biên). Kỹ thuật: @ParameterizedTest + @CsvSource (biên Form), @Timeout. Yêu cầu: Y3, Y4. File: `controllers/category/TC_CAT_04_SaveErrorForwardsFormControllerTest.java` |

### 3.4. Quản lý đồ uống, tìm kiếm và phân trang (Lab 5 - Bài 1)

*Thư mục: `src/test/java/com/polycoffee/controllers/drink/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_DRINK_01** | DrinkController.doGet (/manager/drinks) | DrinkService.search (mock) trả Page 1/1; CategoryService trả 4 loại | Không có tham số | 1. Mock request GET /manager/drinks.<br>2. Gọi controller.service. | drinkService.search("", null, null, 1) được gọi; attributes `page`, `categories`, `keyword`, `query` được đặt; forward tới `/WEB-INF/views/manager/drink/list.jsp`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y3. File: `controllers/drink/TC_DRINK_01_ListDefaultControllerTest.java` |
| **TC_DRINK_02** | DrinkController.doGet (/manager/drinks) | DrinkService.search (mock) | keyword=cà phê, categoryId=1, available=false, page=2 | 1. Mock request GET với các tham số.<br>2. Gọi controller.service. | drinkService.search("cà phê", 1, false, 2) được gọi đúng tham số; attribute `query` chứa keyword (đã URL-encode), categoryId=1 và available=false để giữ bộ lọc khi chuyển trang. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương (tổ hợp bộ lọc). Yêu cầu: Lab 5 - Bài 1. File: `controllers/drink/TC_DRINK_02_SearchByNameCategoryStatusControllerTest.java` |
| **TC_DRINK_03** | DrinkController.doGet (/manager/drinks) | DrinkService.search (mock) | page: "abc", "" (rỗng), "0", "-3" và không truyền | 1. Mock request GET với từng giá trị page.<br>2. Gọi controller.service. | Controller không ném NumberFormatException; giá trị không phải số, rỗng hoặc thiếu được đưa về 1; giá trị là số (kể cả 0 và -3) được truyền nguyên cho service, service mới kẹp về trang hợp lệ; vẫn forward list.jsp. Mỗi bộ chạy dưới 2 giây. | Pass | Loại: BV (Giá trị biên). Kỹ thuật: @ParameterizedTest + @CsvSource (biên Form), @Timeout. Yêu cầu: Lab 5 - Bài 1, Y4. File: `controllers/drink/TC_DRINK_03_InvalidPageParamControllerTest.java` |
| **TC_DRINK_04** | DrinkController.doPost (action=save) | DrinkService (mock) không ném lỗi; request không phải multipart (không có ảnh) | name=Trà sữa, unitPrice=25000, discount=10 (%), categoryId=2, available=true, id rỗng | 1. Mock request POST với dữ liệu trên.<br>2. Gọi controller.service. | drinkService.create được gọi với Drink(name="Trà sữa", unitPrice=25000, discount=0.1, categoryId=2, available=true); redirect tới `/polycoffee/manager/drinks`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y3. File: `controllers/drink/TC_DRINK_04_CreateDrinkFromFormControllerTest.java` |

### 3.5. Quản lý nhân viên (Lab 5 - Bài 2)

*Thư mục: `src/test/java/com/polycoffee/controllers/staff/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_STAFF_01** | StaffController.doGet (/manager/staff) | UserService.search (mock) trả Page | name=Nhân, email=staff1, enabled=true, page=1; và trường hợp không có tham số | 1. Mock request GET với tham số.<br>2. Gọi controller.service. | userService.search("Nhân", "staff1", true, 1) được gọi; không tham số thì search("", "", null, 1); attribute `page`, `query` được đặt; forward tới `/WEB-INF/views/manager/staff/list.jsp`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương (tổ hợp bộ lọc). Yêu cầu: Lab 5 - Bài 2. File: `controllers/staff/TC_STAFF_01_SearchStaffControllerTest.java` |
| **TC_STAFF_02** | StaffController.doPost (action=save) | UserService (mock) không ném lỗi | id rỗng, fullname=Nguyễn An, email=an@polycoffee.com, password=abc123, enabled=true | 1. Mock request POST.<br>2. Gọi controller.service. | userService.create được gọi với User(fullname="Nguyễn An", email="an@polycoffee.com", manager=false, enabled=true) và password thô "abc123"; redirect tới `/polycoffee/manager/staff`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Y3. File: `controllers/staff/TC_STAFF_02_CreateStaffControllerTest.java` |

### 3.6. Phiếu bán hàng của nhân viên (Slide 1 - Nhân viên)

*Thư mục: `src/test/java/com/polycoffee/controllers/bill/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_BILL_01** | BillController.doPost (action=create) | Session user nhân viên id=2; BillService.createBill (mock) trả 42 | action=create | 1. Mock request POST /staff/bills.<br>2. Gọi controller.service. | billService.createBill(user) được gọi; flash "Đã tạo phiếu bán hàng #42"; redirect tới `/polycoffee/staff/bills?action=view&id=42`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Slide 1. File: `controllers/bill/TC_BILL_01_CreateBillRedirectsControllerTest.java` |
| **TC_BILL_02** | BillController.doGet (?action=view) | BillService.getBill (mock) trả BillView; DrinkService.findAvailable trả 1 đồ uống | action=view, id=42 | 1. Mock request GET.<br>2. Gọi controller.service. | Attribute `bill` và `drinks` được đặt; forward tới `/WEB-INF/views/staff/bill/detail.jsp`; không redirect. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Slide 1. File: `controllers/bill/TC_BILL_02_ViewBillControllerTest.java` |
| **TC_BILL_03** | BillController.doPost (action=add) | BillService.addItem (mock) ném lần lượt ValidationException("Số lượng phải lớn hơn 0"), ForbiddenException, NotFoundException, DataAccessException | action=add, id=42, drinkId=1, quantity=0 | 1. Mock request POST.<br>2. Gọi controller.service với từng loại ngoại lệ. | ValidationException: lưu flashError trong session và redirect `/polycoffee/staff/bills?action=view&id=42`. ForbiddenException: sendError(403). NotFoundException: sendError(404). DataAccessException (lỗi hệ thống) không bị nuốt: controller.service ném lại ra ngoài (assertThrows) để container trả HTTP 500. | Pass | Loại: EX (Invalid / Exception). Kỹ thuật: Phân vùng tương đương, assertThrows. Yêu cầu: Y3, Y4. File: `controllers/bill/TC_BILL_03_AddItemErrorFlashesAndRedirectsControllerTest.java` |

### 3.7. Quản lý hóa đơn phía quản lý (Lab 6 - Bài 1)

*Thư mục: `src/test/java/com/polycoffee/controllers/billmanage/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_BILLM_01** | BillManageController.doGet (/manager/bills) | Session user quản lý; BillService.listAll (mock) trả Page | page=2; và trường hợp không có tham số | 1. Mock request GET.<br>2. Gọi controller.service. | billService.listAll(manager, 2) được gọi (không tham số thì page=1); attribute `page` được đặt; forward tới `/WEB-INF/views/manager/bill/list.jsp`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Lab 6 - Bài 1. File: `controllers/billmanage/TC_BILLM_01_ListAllBillsControllerTest.java` |
| **TC_BILLM_02** | BillManageController.doPost (action=cancel) | Session user quản lý; BillService.cancelByManager (mock) | action=cancel, id=42; và action không hợp lệ | 1. Mock request POST /manager/bills.<br>2. Gọi controller.service. | billService.cancelByManager(42, manager) được gọi; flash "Đã hủy hóa đơn #42"; redirect tới `/polycoffee/manager/bills?action=view&id=42`. Khi action sai: sendError(400). | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Lab 6 - Bài 1. File: `controllers/billmanage/TC_BILLM_02_CancelBillControllerTest.java` |

### 3.8. Thống kê top 5 và doanh thu (Lab 6 - Bài 2, 3)

*Thư mục: `src/test/java/com/polycoffee/controllers/stats/`*

| Test case ID | Unit to test | Assumptions | Test data | Steps to be executed | Expected result | Actual result | Comments |
|---|---|---|---|---|---|---|---|
| **TC_STATS_01** | StatsController.doGet (/manager/stats/top-drinks) | StatsService.topDrinks (mock) trả danh sách đồ uống | Không có from/to | 1. Mock request GET /manager/stats/top-drinks.<br>2. Gọi controller.service. | statsService.topDrinks(hôm nay - 29 ngày, hôm nay) được gọi; attributes `topDrinks`, `to` được đặt; forward tới `/WEB-INF/views/manager/stats/top-drinks.jsp`. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Lab 6 - Bài 2. File: `controllers/stats/TC_STATS_01_TopDrinksDefaultRangeControllerTest.java` |
| **TC_STATS_02** | StatsController.doGet (/manager/stats/top-drinks) | StatsService.topDrinks (mock) | from=2026-11-01, to=2026-11-30 | 1. Mock request GET với from, to.<br>2. Gọi controller.service. | statsService.topDrinks(LocalDate 2026-11-01, LocalDate 2026-11-30) được gọi đúng tham số; attributes `from`, `to` là hai ngày đó. | Pass | Loại: HP (Happy path). Kỹ thuật: Phân vùng tương đương. Yêu cầu: Lab 6 - Bài 2. File: `controllers/stats/TC_STATS_02_TopDrinksCustomRangeControllerTest.java` |
| **TC_STATS_03** | StatsController.doGet | StatsService (mock) | from: "abc", "2026-13-01", "31/12/2026", "2026-02-30" | 1. Mock request GET với từng giá trị from sai định dạng.<br>2. Gọi controller.service. | Controller không ném lỗi; attribute `error` có chữ "Ngày không hợp lệ"; service không được gọi; vẫn forward `/WEB-INF/views/manager/stats/top-drinks.jsp`. Mỗi bộ chạy dưới 2 giây. | Pass | Loại: BV (Giá trị biên). Kỹ thuật: @ParameterizedTest + @CsvSource (biên Form), @Timeout. Yêu cầu: Y4. File: `controllers/stats/TC_STATS_03_InvalidDateFormatControllerTest.java` |
| **TC_STATS_04** | StatsController.doGet (/manager/stats/revenue) | StatsService.revenue (mock) trả RevenueReport 1 điểm doanh thu 0 | from=to=2026-11-10 | 1. Mock request GET /manager/stats/revenue?from=2026-11-10&to=2026-11-10.<br>2. Gọi controller.service. | statsService.revenue(2026-11-10, 2026-11-10) được gọi; attribute `report` được đặt (tổng doanh thu 0); forward tới `/WEB-INF/views/manager/stats/revenue.jsp`. | Pass | Loại: BV (Giá trị biên). Kỹ thuật: Giá trị biên (from = to). Yêu cầu: Lab 6 - Bài 3. File: `controllers/stats/TC_STATS_04_RevenueSingleDayControllerTest.java` |

## 4. Kết quả thực hiện

Lệnh: `mvn test -Dtest=*ControllerTest` (JDK 17). Kết quả: **25 Pass, 0 Fail** trên 25 test case có kết quả. Chi tiết từng ID ở cột *Actual result* của mục 3 và trong `target/surefire-reports/`.

## 5. Bảng truy vết yêu cầu

| Yêu cầu | Nội dung | Test case |
|---|---|---|
| Y1 | Đăng nhập / đăng xuất | TC_AUTH_01..04 |
| Y2 | Phân quyền: chuyển trang theo vai trò sau đăng nhập | TC_AUTH_01, TC_AUTH_02 |
| Y3 | CRUD loại đồ uống, đồ uống, nhân viên, hóa đơn | TC_CAT_01..04, TC_DRINK_01..04, TC_STAFF_01..02, TC_BILL_01..03, TC_BILLM_01..02 |
| Y4 | Validate dữ liệu phía server (qua Form) | TC_AUTH_03, TC_CAT_04, TC_DRINK_03, TC_BILL_03, TC_STATS_03 |
| Lab 5 | Tìm kiếm, phân trang | TC_DRINK_02, TC_DRINK_03, TC_STAFF_01 |
| Lab 6 | Hóa đơn phía quản lý, top 5, doanh thu | TC_BILLM_01..02, TC_STATS_01..04 |
| Slide 1 | Nhân viên tạo / xem phiếu; khách xem thực đơn | TC_BILL_01..03, TC_HOME_01..02 |

> Phạm vi: chỉ Controller. Logic Service/DAO, `AuthFilter`/`Utf8Filter`, validate phía client (HTML5) và cấp lại mật khẩu qua email được kiểm tra thủ công, xem danh sách M1 đến M9 trong `TEST_PLAN.md` mục 5.3.
