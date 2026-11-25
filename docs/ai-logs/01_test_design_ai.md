# AI log 01 - Thiết kế Test Plan, Test Case, Specification (Tuần 1)

* **Công cụ:** Claude Code (chạy trong VS Code).
* **Đầu vào đưa cho AI:** `Assignment.pdf`, Lab 1 đến Lab 8, Slide 1 (yêu cầu khách hàng) và Slide 7 (kiểm thử), cùng mã nguồn `src/main/java`.
* **Yêu cầu gửi cho AI (tóm tắt):** "Viết test case, test plan và file specification đúng với dự án hiện tại; làm đúng phạm vi lab yêu cầu."
* **Kỹ thuật AI được yêu cầu áp dụng:** phân vùng tương đương và phân tích giá trị biên (xem `docs/HUONG_DAN_CHI_TIET_6_TUAN.md`, bước 1.5).

## Kết quả AI sinh ra
* `docs/SPECIFICATIONS.md`: đặc tả công nghệ, kiến trúc, phân quyền, URL, quy tắc validate.
* `docs/TEST_PLAN.md`: phạm vi, rủi ro, phương pháp, chiến lược, nguồn lực, tiêu chí kết thúc, quản lý lỗi.
* `docs/TEST_CASES.md`: 73 test case (Test case ID, Unit to test, Assumptions, Test data, Steps, Expected result, Actual result, Comments).

## Phần người làm kiểm tra và quyết định
* Giới hạn phạm vi theo đúng lab: bỏ các quy tắc AI thêm ngoài đề (giới hạn 366 ngày của thống kê, kiểm tra trùng tên đồ uống, quản lý "đánh dấu đã thanh toán", giới hạn số lượng tối đa 99).
* Đối chiếu từng quy tắc trong đặc tả với mã nguồn (độ dài tối đa, biên giá 1 đến 10.000.000, trang 10 dòng, thông báo lỗi).
* Hai lỗi thật phát hiện khi dựng project được ghi ở `TEST_PLAN.md` mục 10.4 (BUG-001, BUG-002).
