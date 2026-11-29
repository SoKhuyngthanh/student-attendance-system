# Hệ thống Điểm danh Sinh viên

Đồ án xây dựng hệ thống quản lý điểm danh sinh viên trên nền tảng web, hỗ trợ mô hình vận hành đa trường đại học với không gian dữ liệu độc lập cho từng trường. Hệ thống kết hợp mã QR động (Dynamic QR Code), mã PIN làm mới theo chu kỳ, đối chiếu tọa độ GPS, dải địa chỉ IP công cộng của trường và định danh thiết bị (Device Fingerprint) nhằm hạn chế tình trạng điểm danh hộ.

## Công nghệ sử dụng

- **Backend**: Java 17, Spring Boot 3.2 (Spring Web, Spring Data JPA, Spring Security, Validation, JavaMail)
- **Xác thực**: JSON Web Token (`jjwt` 0.12.3), mã hóa mật khẩu `BCrypt`
- **Cơ sở dữ liệu**: MySQL 8.0+
- **Xử lý mã QR & Báo cáo**: Google ZXing 3.5.2, Apache POI 5.2.5 (`.xlsx`)
- **Frontend**: HTML5, CSS3, JavaScript thuần, Leaflet (bản đồ số OpenStreetMap), `html5-qrcode` (quét mã qua camera trình duyệt)
- **Quản lý gói & Build**: Apache Maven

## Các phân hệ chức năng

### 1. Quản trị hệ thống
- Khởi tạo không gian dữ liệu cho trường mới và sinh liên kết kích hoạt một lần (hiệu lực 24 giờ) cho tài khoản quản trị trường.
- Cấp lại liên kết kích hoạt khi quản trị viên của trường mất quyền truy cập.
- Đổi mật khẩu cá nhân (không can thiệp vào dữ liệu lớp học và điểm danh của các trường).

### 2. Quản trị viên trường
- Kích hoạt tài khoản lần đầu qua liên kết một lần, khôi phục và đổi mật khẩu.
- Cấu hình tham số định vị và vận hành theo hạ tầng thực tế của trường (bán kính hợp lệ, ngưỡng sai số GPS, biên điều chỉnh cho giảng viên, ngưỡng lệch tối đa, ngưỡng phân tán MAD, thời lượng phiên, chu kỳ làm mới mã, thời hạn đối soát).
- Quản lý danh sách dải địa chỉ IP công cộng của mạng nhà trường.
- Cấp tài khoản sinh viên hàng loạt từ file Excel định danh (MSSV, họ tên, email trường).
- Tra cứu, khóa/mở khóa và cấp lại mật khẩu cho tài khoản thuộc trường.

### 3. Giảng viên
- Đăng ký tài khoản toàn hệ thống qua email và mã OTP, đăng nhập, khôi phục mật khẩu.
- Tạo lớp học phần theo trường, trích xuất danh sách MSSV hợp lệ (Whitelist) từ file Excel và sinh mã QR tĩnh vào lớp.
- Mở phiên điểm danh, chốt tâm điểm phòng học bằng bản đồ số hoặc quét QR từ điện thoại cá nhân để lấy tọa độ GPS thực tế; điều chỉnh bán kính và ngưỡng sai số trong biên cho phép.
- Trình chiếu mã Dynamic QR và mã PIN 6 chữ số tự động làm mới định kỳ; theo dõi danh sách sinh viên quét mã theo thời gian thực.
- Đóng phiên điểm danh, tự động phân tích tương quan cụm tọa độ bằng trung vị và độ lệch tuyệt đối trung vị (MAD) cho các bản ghi chờ đối chiếu.
- Duyệt các bản ghi nghi vấn, điểm danh thủ công cho sinh viên chưa có bản ghi, chốt kết quả buổi học và chỉnh sửa kết quả sau khi chốt (có lưu vết người sửa và thời gian).
- Xuất báo cáo chuyên cần định dạng Excel (`.xlsx`) theo cấu hình mẫu của nhà trường.

### 4. Sinh viên
- Đăng nhập theo trường bằng MSSV, đổi mật khẩu và khôi phục mật khẩu qua email trường.
- Quét mã QR tĩnh để ghi danh vào lớp học phần và xem lịch sử chuyên cần.
- Điểm danh bằng cách quét mã Dynamic QR qua camera hoặc nhập mã PIN 6 chữ số; tự động liên kết thiết bị gốc ở lần điểm danh đầu tiên và nhận kết quả đối chiếu tức thì.

## Cấu trúc thư mục

```text
student-attendance-system/
├── database/
│   └── schema.sql                 # Kịch bản khởi tạo CSDL MySQL và dữ liệu mẫu ban đầu
├── backend/
│   ├── pom.xml                    # Cấu hình Maven và các thư viện phụ thuộc
│   └── src/
│       ├── main/
│       │   ├── java/com/attendance/
│       │   │   ├── config/        # Cấu hình Web MVC, khởi tạo dữ liệu, xử lý ngoại lệ
│       │   │   ├── controller/    # Các REST API Controller
│       │   │   ├── dto/           # Các lớp truyền tải dữ liệu (Request/Response)
│       │   │   ├── entity/        # Các thực thể JPA ánh xạ bảng CSDL
│       │   │   ├── enums/         # Các kiểu liệt kê trạng thái và vai trò
│       │   │   ├── repository/    # Các giao diện truy vấn Spring Data JPA
│       │   │   ├── security/      # Cấu hình Spring Security và bộ lọc JWT
│       │   │   └── service/       # Xử lý nghiệp vụ điểm danh, đối soát và xuất báo cáo
│       │   └── resources/
│       │       ├── static/        # Giao diện HTML, CSS, JS và thư viện tĩnh
│       │       └── application.properties
│       └── test/                  # Kiểm thử đơn vị và kiểm thử tích hợp luồng nghiệp vụ
└── start.bat                      # Script khởi chạy nhanh trên Windows
```

## Cài đặt và chạy dự án

### Yêu cầu môi trường
- JDK 17 trở lên
- Apache Maven 3.8+
- MySQL Server 8.0+

### Các bước thực hiện

1. **Khởi tạo cơ sở dữ liệu**
   - Mở MySQL Workbench hoặc dòng lệnh MySQL, chạy file `database/schema.sql` để tạo cơ sở dữ liệu `attendance_system` (hoặc để hệ thống tự khởi tạo bảng khi chạy lần đầu thông qua tham số `createDatabaseIfNotExist=true`).

2. **Cấu hình kết nối**
   - Kiểm tra thông tin `spring.datasource.username` và `spring.datasource.password` trong file `backend/src/main/resources/application.properties` (hoặc truyền qua biến môi trường `DB_USERNAME`, `DB_PASSWORD`).

3. **Khởi chạy ứng dụng**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   Sau khi khởi động thành công, truy cập ứng dụng tại địa chỉ: `http://localhost:8080`

### Tài khoản khởi tạo sẵn phục vụ kiểm thử

| Vai trò | Phạm vi | Tên đăng nhập | Mật khẩu / Ghi chú |
|---|---|---|---|
| Quản trị hệ thống | Toàn hệ thống | `sysadmin` | `admin123` |
| Quản trị viên trường | `UED` | `admin` | `admin123` |
| Quản trị viên trường | `DTU` | `admin` | Chưa kích hoạt (token: `activate-dtu`) |
| Quản trị viên trường | `NEU` | `admin` | Chưa kích hoạt (token: `activate-neu`) |
| Sinh viên | Theo trường | `MSSV` | `123456` (mặc định khi cấp mới) |

## Kiểm thử trên thiết bị di động

Trình duyệt trên điện thoại yêu cầu kết nối HTTPS để cấp quyền truy cập vị trí GPS và camera khi không truy cập qua `localhost`. Khi thử nghiệm với thiết bị di động thật, có thể mở đường hầm HTTPS tới cổng `8080` bằng `ngrok`:

```bash
ngrok http 8080
```

Sử dụng đường dẫn `https://...` do `ngrok` cung cấp để truy cập đồng thời trên máy tính giảng viên và điện thoại sinh viên.
