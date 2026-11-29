# UniAttend — Hệ thống Điểm danh Sinh viên Đa Trường

Ứng dụng web hoàn chỉnh xây dựng theo đặc tả nghiệp vụ & biểu đồ lớp 21 lớp:
- **Frontend**: HTML5, CSS3 (SaaS Design System), Vanilla JS, tích hợp **Leaflet OpenStreetMap** (bản đồ số chọn tâm điểm) và **html5-qrcode** (quét QR bằng Camera trực tiếp).
- **Backend**: Java 17+, Spring Boot 3.2, Spring Security + JWT, Spring Data JPA, ZXing QR, Apache POI Excel.
- **Database**: MySQL 8.0 / 9.x (`database/schema.sql`) + chế độ dự phòng H2 File DB (`start-h2.bat`).

---

## 1. Khởi chạy trên máy tính (MySQL)

1. Kiểm tra thông tin kết nối MySQL trong `backend/src/main/resources/application.properties` (ứng dụng đã bật sẵn `createDatabaseIfNotExist=true` và `ddl-auto=update`, tự tạo DB `attendance_system`, 17 bảng và 3 trường `UED`, `DTU`, `NEU` ngay lần chạy đầu tiên; hoặc bạn có thể chạy trước `database/schema.sql`).
2. Chạy `start.bat` (hoặc `cd backend && mvn spring-boot:run`).
3. Mở trình duyệt tại: `http://localhost:8080`.
   *(Nếu mang đi bảo vệ ở máy không cài MySQL, chạy `start-h2.bat` để dùng cơ sở dữ liệu file nhúng).*

### Tài khoản mặc định có sẵn
| Vai trò | Trường | Tài khoản | Mật khẩu / Kích hoạt |
|---|---|---|---|
| **QT Hệ thống** | *(Toàn hệ thống)* | `sysadmin` | `admin123` |
| **Admin trường UED** | `UED` | `admin` | **`admin123`** *(đã kích hoạt sẵn để demo ngay)* |
| **Admin trường DTU** | `DTU` | `admin` | Kích hoạt lần đầu với token: `activate-dtu` |
| **Admin trường NEU** | `NEU` | `admin` | Kích hoạt lần đầu với token: `activate-neu` |
| **Sinh viên** *(sau khi Admin cấp)* | Theo trường | `MSSV` | Mặc định `123456` |

---

## 2. Hướng dẫn Demo thực tế với Điện thoại & `ngrok`

1. **Bước 1 — Chạy Backend**: Chạy `start.bat` để ứng dụng mở ở cổng `8080`.
2. **Bước 2 — Mở đường hầm HTTPS bằng ngrok**:
   ```powershell
   ngrok http 8080
   ```
   Copy địa chỉ HTTPS mà ngrok cung cấp (ví dụ `https://abcd-1234.ngrok-free.app`).
   > **Lưu ý**: Mở toàn bộ các tab demo (cả trên máy chiếu Giảng viên lẫn điện thoại Sinh viên) bằng chính địa chỉ `https://abcd-1234.ngrok-free.app` này để mọi mã QR sinh ra đều mang tên miền HTTPS của ngrok!
3. **Bước 3 — Thiết lập nhanh bởi Admin trường (`UED`)**:
   - Vào **Kích hoạt Admin trường** → nhập `activate-ued` → đặt mật khẩu → đăng nhập vai trò **Admin trường (`UED`)**.
   - Ở mục **Tham số hệ thống**: bấm nút **"Áp dụng gợi ý Demo phòng kín"** → **Lưu cấu hình** (giúp tránh rớt GPS khi ở trong tòa nhà kín).
   - Ở mục **Dải IP công cộng**: bấm **"+ Lấy IP mạng hiện tại của tôi"** → **Thêm dải IP** (ghi nhận IP Wi-Fi hội trường làm IP mạng trường).
   - Ở mục **Cấp tài khoản SV**: bấm **Tải file mẫu** rồi tải lên (hoặc dán nhanh danh sách MSSV của các bạn cùng nhóm).
4. **Bước 4 — Giảng viên mở lớp & chiếu QR/PIN**:
   - Đăng ký tài khoản **Giảng viên** (mã OTP hiện trực tiếp trên hộp thông báo Demo) → Tạo lớp học phần tại trường `UED`.
   - Vào lớp → bấm **Mở phiên điểm danh**:
     - Cách 1: Chọn vị trí trên **Bản đồ số Leaflet** (hoặc bấm *Định vị vị trí hiện tại*).
     - Cách 2: Chuyển sang tab **Quét QR bằng Điện thoại Giảng viên**, dùng điện thoại cá nhân quét mã QR trên màn hình để gửi tọa độ GPS thật về máy tính!
   - Sau khi mở phiên, bấm **Phóng to máy chiếu** để hiển thị Dynamic QR + mã PIN 6 số tự động đổi mỗi 15 giây.
5. **Bước 5 — Sinh viên điểm danh trên điện thoại**:
   - Điện thoại mở link ngrok → đăng nhập bằng `MSSV` / `123456`.
   - Chọn **Quét QR Camera** chĩa lên màn chiếu (hoặc quét thẳng bằng Camera mặc định của iPhone/Android, hoặc nhập **Mã PIN 6 số**).
   - Muốn trình diễn các nhánh đặc biệt cho hội đồng (Đổi thiết bị mới, Lệch nhẹ chờ đối chiếu, Từ chối quyền vị trí, Vượt ngưỡng 500m), mở mục *"Tùy chọn mô phỏng kịch bản kiểm thử"* ngay dưới ô nhập mã.
6. **Bước 6 — Đối soát & Xuất Excel**:
   - Giảng viên bấm **Đóng phiên sớm** → hệ thống tự chạy phân tích cụm **Trung vị & MAD** → Giảng viên duyệt / điểm danh thủ công → **Chốt kết quả buổi học** → vào mục **Xuất báo cáo Excel** tải bảng tổng hợp `.xlsx`.
