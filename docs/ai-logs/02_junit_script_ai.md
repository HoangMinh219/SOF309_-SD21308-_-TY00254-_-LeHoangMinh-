# AI log 02 - Viết JUnit 5 cho Controller và Service (Tuần 2)

* **Công cụ:** Claude Code. Phần viết test được chia theo mô-đun, mỗi mô-đun một lượt viết rồi một lượt rà soát độc lập.
* **Yêu cầu gửi cho AI (tóm tắt):** "Dựa vào test case và code Java, tạo thư mục test, đặt tên thư mục cha theo mô-đun (auth, bill, ...), mỗi test case ID là một file riêng trong thư mục đó."
* **Cấu trúc kết quả:** `src/test/java/com/polycoffee/<auth|filter|home|category|drink|staff|bill|billmanage|stats|util>/TC_<MÔ-ĐUN>_<SỐ>_<MôTả>Test.java`, tổng 73 file. Lớp dùng chung `support/Web.java` dựng request, response, session giả lập bằng Mockito.
* **Kỹ thuật dùng:** `@ParameterizedTest` + `@CsvSource` / `@MethodSource` (giá trị biên), `assertThrows` (ngoại lệ nghiệp vụ), `@Timeout`, `@RepeatedTest`, `ArgumentCaptor`, `verify(..., never())`.

## Kiểm chứng
* Lệnh: `mvn test` với JDK 17. Kết quả: **BUILD SUCCESS, 307 lượt test (73 test case), 0 Failure, 0 Error**.
* Đối chiếu tự động: mọi ID trong `TEST_CASES.md` có đúng một file cùng tên trong đúng thư mục; không thiếu, không thừa.
* Cột *Actual result* trong `TEST_CASES.md` lấy từ báo cáo `target/surefire-reports/`.
