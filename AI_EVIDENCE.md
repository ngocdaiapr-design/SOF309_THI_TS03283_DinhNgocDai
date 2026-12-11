# TEST PLAN & MINH CHỨNG ỨNG DỤNG AI — SOF309

## PHẦN 1: TEST PLAN NGẮN GỌN (Y2)

1. **Mục tiêu kiểm thử:** Đảm bảo các chức năng xác thực (`AuthService`, `LoginServlet`, `RegisterServlet`, `LogoutServlet`), quản lý sách (`BookService`, `BookServlet`, `books.jsp`) và tính phí mượn (`BorrowFeeService`) hoạt động đúng theo đặc tả `BUSINESS_RULES.md`.
2. **Phạm vi kiểm thử:**
   - **Unit Test (JUnit 5):** `AuthService`, `BookService`, `BorrowFeeService` (12 TC).
   - **Servlet Integration/Mock Test (TestNG):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet` (8 TC, gồm 3 TC `smoke`).
   - **E2E UI Test (Selenium WebDriver - POM):** Luồng `/register`, `/login`, `/books` CRUD & tìm kiếm (8 TC).
3. **Công cụ & Môi trường:** Java 17, Embedded Tomcat 10.1 (Jakarta Servlet), Maven 3.9+, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0, ExtentReports 5.1.2, GitHub Actions (Ubuntu + Chrome Headless).
4. **Chiến lược dữ liệu test:**
   - Gọi `DataStore.getInstance().reset()` tại `@BeforeEach` / `@BeforeMethod` cho Unit và Servlet test để cô lập dữ liệu trên RAM.
   - Sử dụng dữ liệu động gắn timestamp (`u<6 số>`, `BK-<6 số>`) cho Selenium E2E test để chạy lặp nhiều lần không bị lỗi trùng khóa.
5. **Tiêu chí Pass/Fail:** Test Case đạt `Pass` khi kết quả thực tế khớp 100% với quy tắc nghiệp vụ trong `BUSINESS_RULES.md`. Mọi sai lệch của `src/main/` được ghi nhận trung thực là `Fail` (Bug hệ thống), không sửa code DEV.

---

## PHẦN 2: MINH CHỨNG 5 GIAI ĐOẠN SỬ DỤNG AI (Y6)

### Giai đoạn 1: Gen AI + RAG thiết kế Test Case
- **Prompt đã sử dụng:** *"Đóng vai QA Engineer. Dựa trên đặc tả nghiệp vụ `BUSINESS_RULES.md` đính kèm, hãy thiết kế tối thiểu 28 Test Case áp dụng phân vùng tương đương, giá trị biên và negative test, chia rõ 3 phần: JUnit 5 (12 TC), TestNG (8 TC, có tag smoke), Selenium POM (8 TC)."*
- **Kết quả AI tạo ra:** Bảng 28 Test Case (`JU-01..JU-12`, `TN-01..TN-08`, `SE-01..SE-08`) bao phủ đủ các mốc giảm giá (`1, 6, 7, 13, 14, 29, 30` ngày), ngưỡng mã ưu đãi (`STUDENT10`, `VIP20`), tài khoản bị khóa `locked`, kiểm soát session và CRUD sách.
- **Đánh giá & Chỉnh sửa của sinh viên:** Rà soát và bổ sung thêm case kiểm tra trần giảm giá tối đa (`30_000` cho `STUDENT10` và `80_000` cho `VIP20`) cũng như biên `copies = 0` và `copies = 1000`.

### Giai đoạn 2: Sinh Page Object & Test Script
- **Prompt đã sử dụng:** *"Viết bộ test JUnit 5 dùng `@ParameterizedTest`, TestNG dùng Mockito mock Servlet, và Selenium Page Object Model (`LoginPage`, `RegisterPage`, `BooksPage`) theo đúng bảng ID HTML trong `BUSINESS_RULES.md` và `pom.xml`."*
- **Kết quả AI tạo ra:** Sinh đầy đủ các lớp `*ServiceTest.java`, `*ServletTestNG.java`, `testng.xml`, và các lớp POM + Extent Report + Screenshot.
- **Đánh giá & Chỉnh sửa của sinh viên:** Kiểm tra đối chiếu selector CSS `#book-table tr[data-book-code]` và nút `#btn-edit-{id}`, `#btn-delete-{id}` khớp với `books.jsp`; bổ sung hậu tố timestamp cho dữ liệu tạo mới trên UI.

### Giai đoạn 3: Debug stack trace / lỗi khi chạy test
- **Tình huống lỗi & Prompt:** Khi biên dịch TestNG gặp lỗi `package javax.servlet does not exist` và xung đột profile Surefire khi chạy `-Dgroups=smoke`. Đã hỏi AI nguyên nhân dựa trên `pom.xml`.
- **Kết quả AI phân tích:** Dự án dùng Embedded Tomcat 10.1 nên toàn bộ API Servlet nằm ở namespace `jakarta.servlet.*` thay vì `javax.servlet.*`; đồng thời `pom.xml` đã cấu hình sẵn profile `testng-groups` tự kích hoạt khi truyền `-Dgroups=smoke`.
- **Hành động khắc phục:** Đổi toàn bộ import sang `jakarta.servlet.*` và chạy đúng lệnh `mvn test -Ptestng -Dgroups=smoke`.

### Giai đoạn 4: Sinh & giải thích file YAML GitHub Actions
- **Prompt đã sử dụng:** *"Tạo `.github/workflows/ci.yml` cho dự án Maven Java 17 này để chạy JUnit 5, TestNG smoke, TestNG full, khởi chạy nền `AppServer` trên cổng 8080 trước khi chạy Selenium headless, và upload báo cáo + screenshot lên Artifacts."*
- **Kết quả AI tạo ra:** File `ci.yml` hoàn chỉnh với vòng lặp `curl` kiểm tra healthcheck cổng `8080`, biến môi trường `HEADLESS=true`, bước dừng tiến trình server `kill $SERVER_PID` với `if: always()`, và `actions/upload-artifact@v4`.
- **Đánh giá & Chỉnh sửa của sinh viên:** Giữ nguyên cấu trúc và kiểm tra thành công trên tab Actions của GitHub.

### Giai đoạn 5: AI Code Review & quyết định tiếp thu
- **Prompt đã sử dụng:** *"Review toàn bộ code trong `src/test/` để phát hiện rủi ro flaky test, rò rỉ dữ liệu giữa các test hoặc vi phạm nguyên tắc không sửa `src/main/`."*
- **Kết quả & Quyết định tiếp thu:**
  - **Tiếp thu:** Bổ sung `DataStore.getInstance().reset()` vào `@BeforeEach` / `@BeforeMethod` của mọi class Unit/Servlet test; thêm `if: always()` cho bước upload artifacts trên CI để vẫn thu được báo cáo & ảnh chụp màn hình ngay cả khi có test fail.
  - **Từ chối / Điều chỉnh:** AI gợi ý thêm `Thread.sleep(2000)` sau mỗi thao tác click trong Selenium, nhưng sinh viên từ chối và giữ `implicitlyWait` + truy vấn trực tiếp phần tử sau reload trang để tránh làm chậm bộ test.