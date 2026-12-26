# Gia Phả Online – Backend

API cho ứng dụng quản lý gia phả dòng họ trực tuyến: cây gia phả, thành viên, sự kiện và ngày giỗ, bài viết, album,
quỹ họ, mộ phần, gói dịch vụ và thanh toán VNPay. Frontend nằm ở dự án `KLTN_GIAPHAONLINE_FE`.

## Mục lục

- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Tính năng](#tính-năng)
- [Cách chạy project](#cách-chạy-project)
- [Cấu hình](#cấu-hình)
- [Cấu trúc thư mục](#cấu-trúc-thư-mục)
- [Lỗi thường gặp](#lỗi-thường-gặp)

## Công nghệ sử dụng

| Nhóm | Công nghệ | Dùng để |
|---|---|---|
| Nền tảng | Java 21, Spring Boot 3.5.9, Maven (có sẵn wrapper) | Khung ứng dụng |
| API | Spring Web, Bean Validation, springdoc-openapi 2.8.0 | REST API và Swagger UI |
| Bảo mật | Spring Security, OAuth2 Resource Server (JWT), Bucket4j 8.10.1 | Xác thực, phân quyền, giới hạn tần suất |
| Dữ liệu | PostgreSQL 16, Spring Data JPA (Hibernate), MyBatis 3.0.5 | JPA cho CRUD, MyBatis cho query đọc phức tạp (dashboard, cây, thống kê dung lượng) |
| Cache / phiên | Redis 7 | Phiên đăng nhập, cache |
| Hàng đợi | RabbitMQ 3 (AMQP + plugin STOMP) | Gửi email nền, chuyển tiếp thông báo realtime |
| Realtime | Spring WebSocket (STOMP, SockJS) | Đẩy tín hiệu thông báo |
| Lưu trữ file | MinIO 8.5.7 (client) | Ảnh, video, tài liệu |
| Email | Spring Mail (Gmail SMTP), Thymeleaf | Mẫu và gửi email |
| Thanh toán | VNPay (sandbox) | Mua, gia hạn, đổi gói dịch vụ |
| Xử lý nội dung | Jsoup, JavaCV (FFmpeg), ZXing | Làm sạch HTML, xử lý video, tạo mã QR |
| Tiện ích | Lombok, MapStruct 1.5.5 | Giảm code lặp, chuyển đổi entity và DTO |
| Triển khai | Docker, Docker Compose | Chạy cả hệ thống |

## Tính năng

### Tài khoản và bảo mật

- Đăng ký, xác thực tài khoản qua email, gửi lại mail xác thực, đăng ký theo lời mời.
- Đăng nhập bằng JWT (access token và refresh token), đăng xuất, đăng xuất mọi thiết bị, xem danh sách phiên.
- Quên và đặt lại mật khẩu bằng OTP, đổi mật khẩu, đổi ảnh đại diện.
- Quản trị tài khoản: tạo, sửa, khoá, gán vai trò, xoá mềm và xoá vĩnh viễn.
- Phân quyền theo vai trò và quyền, ở hai phạm vi:

| Vai trò | Phạm vi | Quyền chính |
|---|---|---|
| `SYSTEM_ADMIN` | Hệ thống | Toàn quyền quản trị hệ thống |
| `SYSTEM_CONTENT_MANAGER` | Hệ thống | Quản lý bài viết, danh mục của hệ thống |
| `FAMILY_ADMIN` | Dòng họ | Toàn quyền trong dòng họ |
| `FAMILY_EDITOR` | Dòng họ | Thêm, sửa nội dung; không quản lý thành viên, gói cước |
| `FAMILY_VIEWER` | Dòng họ | Chỉ xem, được gửi yêu cầu nâng cấp gói |

- Giới hạn tần suất theo IP (mặc định 50 request/phút; đăng nhập, đăng ký, OTP là 10).
- Nhật ký thao tác (audit log), tra cứu theo dòng họ, đối tượng hoặc người thực hiện.

### Dòng họ và thành viên

- Tạo, xem, xoá dòng họ.
- Mời thành viên qua email; chấp nhận, từ chối, huỷ lời mời.
- Đổi vai trò, xoá thành viên.

### Cây gia phả

- Quản lý nhiều nhánh/danh mục gia phả trong một dòng họ.
- Thêm thuỷ tổ, vợ/chồng, con (một hoặc nhiều), sửa quan hệ, sắp xếp thứ tự con.
- Nhập danh sách người hàng loạt.
- Thùng rác: khôi phục người đã xoá trong 30 ngày.
- Đề xuất chỉnh sửa thông tin một người, quản trị viên duyệt hoặc từ chối.
- Tra cứu cách xưng hô (quan hệ họ hàng) giữa hai người.
- Mã QR cho từng người.
- Link chia sẻ cây công khai, có hạn (1–365 ngày, mặc định 30) và thu hồi được.
- Ảnh của từng người, trang tưởng niệm và lời tưởng nhớ.

### Mộ phần, giỗ chạp và sự kiện

- Thông tin, ảnh và vị trí mộ phần.
- Sự kiện dòng họ theo lịch dương hoặc âm, lặp lại, nhắc trước.
- Tự sinh sự kiện giỗ hằng năm (âm lịch) từ ngày mất.
- Lễ cúng, trình tự nghi lễ (timeline) và danh sách chuẩn bị lễ vật.

### Nội dung và sinh hoạt dòng họ

- Bảng tin dòng họ: bài đăng kèm ảnh/video, danh mục bài đăng.
- Album ảnh, video: tải một hoặc nhiều file, thêm bằng liên kết.
- Thành tích của dòng họ và thành viên.
- Quỹ họ: ghi thu chi, tổng hợp số dư.

### Gói dịch vụ và thanh toán

- Quản lý gói dịch vụ (bật, tắt, hạn mức).
- Báo giá, mua, gia hạn, đổi gói qua VNPay (callback và IPN).
- Theo dõi hạn mức sử dụng và lịch sử gói của dòng họ.
- Tự đối soát giao dịch quá hạn, tự chuyển trạng thái khi gói hết hạn.

### Thông báo và email

- Thông báo trong ứng dụng, đẩy realtime qua WebSocket. Chi tiết: [docs/realtime-notification.md](docs/realtime-notification.md).
- Email gửi theo mô hình Transactional Outbox, tự thử lại và cảnh báo quản trị viên (trong app, Telegram) khi gửi hỏng.
  Chi tiết: [docs/email-outbox.md](docs/email-outbox.md).

### Hệ thống

- Bài viết công khai của website và danh mục bài viết: xuất bản, gỡ, đánh dấu nổi bật.
- Góp ý của người dùng và xử lý góp ý.
- Dashboard cho dòng họ và cho toàn hệ thống.
- Thông báo lỗi song ngữ Việt/Anh theo header `Accept-Language` (email và thông báo chỉ có tiếng Việt).

### Công việc chạy tự động

| Thời điểm | Công việc |
|---|---|
| 00:00 | Xử lý gói dịch vụ hết hạn |
| 00:01 | Cập nhật ngày diễn ra kế tiếp của sự kiện |
| 00:05 và khi khởi động | Đồng bộ lịch giỗ |
| 00:30 | Xoá hẳn mục quá hạn trong thùng rác |
| 07:00 | Gửi thông báo và email nhắc sự kiện |
| Mỗi 10 giây | Đẩy email còn chờ vào hàng đợi |
| Mỗi 2 phút | Đối soát giao dịch VNPay |
| Mỗi 5 phút | Cảnh báo email gửi hỏng |

## Cách chạy project

Có hai cách:

- **Cách A – chạy để phát triển:** hạ tầng chạy bằng Docker, backend chạy bằng Maven với profile `dev`.
- **Cách B – chạy tất cả bằng Docker Compose**, backend dùng profile `prod`.

### Yêu cầu

- Docker Desktop (hoặc Docker Engine và Docker Compose).
- JDK 21 trở lên, chỉ cần cho cách A. Đặt `JAVA_HOME` trỏ tới JDK.
- Không cần cài Maven: dùng `mvnw.cmd` (Windows) hoặc `./mvnw` (Linux, macOS).

Các lệnh dưới đây dùng PowerShell và chạy tại thư mục gốc của backend.

### Bước chung 1: tạo file `.env`

Tạo file `.env` ở thư mục gốc (file này không được commit):

```env
SERVER_PORT=8080

# PostgreSQL
DB_USERNAME=root
DB_PASSWORD=root

# Redis
REDIS_PASSWORD=root

# RabbitMQ
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest

# MinIO (trùng với giá trị trong application-dev.properties)
MINIO_ACCESS_KEY=admin
MINIO_SECRET_KEY=admin123

# Frontend
FRONTEND_URL=http://localhost:5173

# Gmail SMTP (dùng App Password)
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# JWT (chuỗi bí mật dài, tối thiểu 32 ký tự; thời hạn tính bằng mili giây)
JWT_SECRET=change-me-to-a-long-random-secret-at-least-32-characters-long
JWT_EXPIRATION=9000000
JWT_REFRESHABLE_DURATION=2592000000

# VNPay sandbox
PAY_URL=https://sandbox.vnpayment.vn/paymentv2/vpcpay.html
TMN_CODE=YOUR_TMN_CODE
SECRET_KEY=YOUR_SECRET_KEY
RETURN_URL=http://localhost:8080/api/v1/payments/vnpay/callback
VERSION=2.1.0
```

> `SERVER_PORT=8080` là bắt buộc ở cách B: profile `prod` mặc định cổng 9999, còn Compose mở cổng 8080.

### Bước chung 2: mở cổng STOMP cho RabbitMQ (chỉ cách A)

`compose.yml` chưa mở cổng 61613, nên backend chạy ngoài Docker sẽ không kết nối được STOMP (mất thông báo realtime).
Tạo file `compose.override.yml` cạnh `compose.yml`, Docker Compose tự đọc file này:

```yaml
services:
  rabbitmq:
    ports:
      - "61613:61613"
```

### Cách A: chạy để phát triển

**1. Khởi động hạ tầng**

```powershell
docker compose up -d postgres redis rabbitmq minio
```

**2. Tạo bucket MinIO (một lần)**

Mở `http://localhost:9001`, đăng nhập bằng `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY`, tạo bucket tên `family`.
Ứng dụng không tự tạo bucket này.

**3. Nạp biến môi trường**

Spring Boot không tự đọc `.env`. Nạp vào phiên PowerShell hiện tại:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#\s][^=]*=' } | ForEach-Object { $name, $value = $_ -split '=', 2; Set-Item "Env:$($name.Trim())" $value.Trim() }
```

Profile `dev` chưa khai báo mật khẩu Redis, trong khi Redis của Compose có mật khẩu:

```powershell
$env:SPRING_DATA_REDIS_PASSWORD = "root"
```

**4. Chạy ứng dụng**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Linux / macOS:

```bash
set -a; . ./.env; set +a
export SPRING_DATA_REDIS_PASSWORD=root
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Chạy bằng IntelliJ IDEA:** trong Run Configuration, đặt Active profile `dev`, chọn file `.env` ở mục
Environment variables, thêm `SPRING_DATA_REDIS_PASSWORD=root`.

Profile `dev` dùng sẵn PostgreSQL `localhost:5432/giaphaonline` (`root`/`root`), MinIO `admin`/`admin123` và
RabbitMQ `guest`/`guest`. Muốn đổi thì sửa `application-dev.properties`.

### Cách B: chạy tất cả bằng Docker Compose

```powershell
docker compose up -d --build
```

Sau khi các container chạy, tạo bucket `family` như bước A.2.

Xem log và dừng:

```powershell
docker compose logs -f backend
```

```powershell
docker compose down
```

Thêm `-v` vào lệnh `down` sẽ **xoá toàn bộ dữ liệu** (database, file, hàng đợi).

### Sau khi chạy

| Dịch vụ | Địa chỉ |
|---|---|
| API | `http://localhost:8080/api/v1` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| RabbitMQ Management | `http://localhost:15672` |
| MinIO Console | `http://localhost:9001` |

**Dữ liệu khởi tạo:** lần chạy đầu, ứng dụng tự tạo bảng (Hibernate `ddl-auto=update`), quyền và vai trò.

**Tài khoản quản trị:**

- Profile `dev`: `admin@gmail.com` / `Admin@123`.
- Profile `prod`: chỉ tạo khi đặt `ADMIN_PASSWORD` trong `.env` (email đổi bằng `ADMIN_EMAIL`).

### Build và test

```powershell
.\mvnw.cmd clean package -DskipTests
```

```powershell
.\mvnw.cmd test "-DargLine=-Duser.timezone=Asia/Ho_Chi_Minh"
```

Test cần hạ tầng đang chạy, đã nạp `.env`, và đặt `$env:SPRING_PROFILES_ACTIVE = "dev"`.

## Cấu hình

| File | Nội dung |
|---|---|
| `application.properties` | Cấu hình chung |
| `application-dev.properties` | Phát triển, các dịch vụ ở `localhost` |
| `application-prod.properties` | Triển khai, đọc từ biến môi trường |

Biến môi trường không bắt buộc:

| Biến | Ý nghĩa |
|---|---|
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Tài khoản quản trị khởi tạo |
| `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID` | Cảnh báo khi gửi email hỏng |
| `VNPAY_API_URL` | API tra cứu giao dịch VNPay |
| `VNPAY_CONFIRM_ON_RETURN` | Mặc định `true` để chạy được trên localhost; đặt `false` khi đã khai báo IPN URL |
| `MINIO_PUBLIC_URL` | Địa chỉ MinIO mà trình duyệt truy cập được |
| `APP_WEBSOCKET_STOMP_HOST`, `_PORT`, `_USERNAME`, `_PASSWORD` | Kết nối STOMP tới RabbitMQ |

Khi triển khai thật: đổi mọi mật khẩu mặc định, đặt `JWT_SECRET` mới và đặt `MINIO_PUBLIC_URL` theo tên miền thật.

## Cấu trúc thư mục

```text
src/main/java/com/codewithdang/kltn_giaphaonline
├── config        cấu hình: security, cors, redis, rabbitmq, minio, websocket, audit
├── constants     đường dẫn API, quyền, vai trò, loại và trạng thái (hằng số int, không dùng enum)
├── controller    REST controller
├── dto           request / response
├── entity        entity JPA
├── events        producer, consumer, listener cho email
├── exception     mã lỗi và xử lý lỗi
├── i18n          đa ngôn ngữ
├── mapper        MapStruct
├── repository    repository JPA; repository/query là MyBatis
├── service       nghiệp vụ
└── utils         tiện ích (đổi lịch âm dương, VNPay, HTML...)

src/main/resources
├── mybatis          file XML của MyBatis
├── i18n             messages.properties
├── templates/email  mẫu email
└── db/migration     script SQL cũ (không tự chạy vì Flyway chưa được thêm vào dependency)
```

## Lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| `Could not resolve placeholder 'JWT_SECRET'` (hoặc biến khác) | Chưa nạp `.env` vào phiên chạy |
| Lỗi xác thực Redis (`NOAUTH`) | Đặt `SPRING_DATA_REDIS_PASSWORD` đúng với mật khẩu Redis |
| Khi chạy test, PostgreSQL báo `invalid value for parameter "TimeZone": "Asia/Saigon"` | Thêm `-Duser.timezone=Asia/Ho_Chi_Minh` cho JVM |
| Upload file lỗi | Kiểm tra đã tạo bucket `family` |
| Không nhận thông báo realtime | Bật plugin `rabbitmq_stomp` và mở cổng 61613 |
| Cổng 5432 hoặc 6379 đã được dùng | Tắt dịch vụ hoặc container đang chiếm cổng |
