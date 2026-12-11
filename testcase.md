# DANH SÁCH TEST CASE — LIBRARY MINI (SOF309)

## 1. JUnit 5 — Unit Test tầng Service (12 Test Cases)

| TC ID | Class / Rule | Tên Test Case | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế |
| :--- | :--- | :--- | :--- | :--- | :--- |
| JU-01 | AuthService (`BR-AUTH-01`) | Đăng nhập hợp lệ tài khoản thường | `username="student"`, `password="Student123"` | Trả về `User` (`role="USER"`, `active=true`) | Pass |
| JU-02 | AuthService (`BR-AUTH-01`) | Đăng nhập không phân biệt hoa/thường & có khoảng trắng | `username="  ADMIN  "`, `password="Admin123"` | Trả về `User` (`role="ADMIN"`, `active=true`) | Pass |
| JU-03 | AuthService (`BR-AUTH-01`) | Đăng nhập tài khoản bị khóa | `username="locked"`, `password="Locked123"` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Pass |
| JU-04 | AuthService (`BR-AUTH-01`) | Đăng nhập sai mật khẩu hoặc rỗng/null | `username=""` / `null` / `password="WrongPass"` | Trả về `null` | Pass |
| JU-05 | AuthService (`BR-AUTH-02`, `03`) | Đăng ký tài khoản mới hợp lệ | `"new_user01"`, `"new01@example.com"`, `"Pass1234"`, `"Pass1234"` | Tạo `User` mới với `role="USER"`, `active=true` | Pass |
| JU-06 | AuthService (`BR-AUTH-02`, `03`) | Đăng ký thất bại (trùng user / sai confirm / pass yếu) | `username="admin"` hoặc `confirmPassword` lệch | Ném `IllegalArgumentException` | Pass |
| JU-07 | BookService (`BR-BOOK-02`) | Tạo sách mới hợp lệ & chuẩn hóa mã hoa | `code="bk-101"`, `title="Clean Architecture"`, `price=25000`, `copies=5`, `category="Software"` | Tạo `Book` với `code="BK-101"` | Pass |
| JU-08 | BookService (`BR-BOOK-02`) | Tạo sách lỗi (trùng mã, giá biên `0`/`1000001`, bản sao `-1`/`1001`) | Giá trị vi phạm biên hoặc trùng `BK-001` | Ném `IllegalArgumentException` | Pass |
| JU-09 | BookService (`BR-BOOK-02`, `03`) | Cập nhật sách & tìm kiếm không phân biệt hoa thường | Update sách có `id` hợp lệ; `search("design")` | Cập nhật thành công; tìm thấy `BK-004` | Pass |
| JU-10 | BorrowFeeService (`BR-FEE-01`, `02`) | Tính phí theo các mốc biên thời lượng mượn | `rate=10000`, `days` = `1, 6, 7, 13, 14, 29, 30` | Giảm tương ứng `0%`, `5%`, `10%`, `15%` | Pass |
| JU-11 | BorrowFeeService (`BR-FEE-03`) | Áp dụng mã `STUDENT10` (ngưỡng `100_000`, trần `30_000`) | `(10000, 5, "STUDENT10")` và `(100000, 5, "student10")` | `50000` (chưa đạt ngưỡng) và `470000` (giảm tối đa `30000`) | Pass |
| JU-12 | BorrowFeeService (`BR-FEE-01`, `03`) | Áp dụng mã `VIP20` (trần `80_000`) & lỗi đầu vào/mã lạ | `(500000, 2, "vip20")`, `days=0`, `days=366`, `code="UNKNOWN"` | `920000` cho `VIP20`; ném `IllegalArgumentException` khi lỗi | Pass |

## 2. TestNG — Servlet Test & Group `smoke` (8 Test Cases)

| TC ID | Servlet / Rule | Group | Tên Test Case | Dữ liệu / Điều kiện | Kết quả mong đợi | Kết quả thực tế |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TN-01 | LoginServlet (`BR-AUTH-01`) | `smoke`, `regression` | `POST /login` hợp lệ | `username="student"`, `password="Student123"` | Lưu `currentUser` vào session & redirect `/books` | Pass |
| TN-02 | LoginServlet (`BR-AUTH-01`) | `regression` | `POST /login` sai mật khẩu | `username="student"`, `password="WrongPass"` | Gán attribute `error` & forward `/WEB-INF/views/login.jsp` | Pass |
| TN-03 | LogoutServlet (`BR-AUTH-04`) | `smoke`, `regression` | `GET /logout` hủy phiên | Có `HttpSession` đang hoạt động | Gọi `session.invalidate()` & redirect `/login` | Pass |
| TN-04 | RegisterServlet (`BR-AUTH-03`) | `regression` | `POST /register` hợp lệ | Thông tin user mới đầy đủ, hợp lệ | Gán attribute `success` & forward `/WEB-INF/views/login.jsp` | Pass |
| TN-05 | RegisterServlet (`BR-AUTH-03`) | `regression` | `POST /register` trùng user | `username="admin"` | Gán attribute `error` & forward `/WEB-INF/views/register.jsp` | Pass |
| TN-06 | BookServlet (`BR-BOOK-01`) | `smoke`, `regression` | `GET /books` chưa đăng nhập | `session == null` | Redirect về `/login` | Pass |
| TN-07 | BookServlet (`BR-BOOK-01`) | `regression` | `POST /books` chưa đăng nhập | `session == null` | Redirect về `/login`, không thay đổi dữ liệu | Pass |
| TN-08 | BookServlet (`BR-BOOK-03`) | `regression` | `GET /books` đã đăng nhập | `session` có `currentUser` hợp lệ | Forward tới `/WEB-INF/views/books.jsp` | Pass |

## 3. Selenium WebDriver — E2E UI Test theo POM (8 Test Cases)

| TC ID | Trang / Luồng | Tên Test Case | Dữ liệu / Thao tác UI | Kết quả mong đợi | Kết quả thực tế |
| :--- | :--- | :--- | :--- | :--- | :--- |
| SE-01 | `/register` | Đăng ký tài khoản mới thành công | `u<6 số timestamp>`, email động, `Pass1234` | Chuyển hướng `/login` hoặc hiển thị `#success-msg` | Pass |
| SE-02 | `/register` | Đăng ký lỗi khi mật khẩu xác nhận lệch | `password="Pass1234"`, `confirmPassword="Different123"` | Hiển thị `#error-msg` và giữ lại giá trị `#username` | Pass |
| SE-03 | `/login` | Đăng nhập thành công | `student` / `Student123` | Điều hướng `/books`, hiển thị `#welcome-user` | Pass |
| SE-04 | `/login` | Đăng nhập thất bại với tài khoản khóa | `locked` / `Locked123` | Ở lại `/login`, hiển thị `#error-msg` | Pass |
| SE-05 | `/books` | Thêm sách mới thành công | Mã động `BK-<6 số timestamp>`, điền form `#book-form` → `#btn-save` | Hiển thị `#success-msg`, xuất hiện dòng mới trong `#book-table` | Pass |
| SE-06 | `/books` | Tìm kiếm sách theo từ khóa | Nhập `BK-004` vào `#search-input` → `#btn-search` | `#book-table` lọc hiển thị đúng dòng `BK-004` | Pass |
| SE-07 | `/books` | Cập nhật tên sách thành công | Bấm `#btn-edit-{id}`, đổi `#title` → `#btn-save` | Hiển thị `#success-msg`, tên mới cập nhật trên bảng | Pass |
| SE-08 | `/books` | Xóa sách khỏi danh sách | Bấm `#btn-delete-{id}` trên dòng sách vừa tạo | Hiển thị `#success-msg`, dòng sách biến mất khỏi bảng | Pass |