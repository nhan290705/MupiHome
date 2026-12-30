# Chạy và kiểm thử MupiHome

## 1. Chạy trong IntelliJ

1. Mở dự án chứa pom.xml bằng JDK 17. Giữ kết nối PostgreSQL hiện có trong mupihome-local.properties hoặc cấu hình DB_URL, DB_USERNAME và DB_PASSWORD. Chỉ dùng một nguồn cấu hình nhất quán. Database phải tồn tại. Không đưa mật khẩu riêng lên Git.
2. Chọn MupiHomeApplication, đặt thư mục chạy ở thư mục gốc và Active profiles là dev. Khởi động lại ứng dụng để Flyway áp dụng V3–V7. Nếu chạy dòng lệnh từ PowerShell có Maven trong PATH, dùng các lệnh dưới đây.
3. Mở [Swagger UI](http://localhost:8080/swagger-ui/index.html) và [OpenAPI](http://localhost:8080/v3/api-docs).

```powershell
$env:SPRING_PROFILES_ACTIVE = 'dev'
mvn spring-boot:run
```

Docker Compose dùng cho máy phát triển. Chạy docker compose up --build với các biến mật khẩu theo compose.yaml. PostgreSQL lưu trên volume pgdata. Ảnh gốc mount chỉ đọc, riêng uploads/media phải cho UID 10001 ghi. Không dùng docker compose down -v khi cần giữ dữ liệu. Chưa kiểm thử Docker trên máy này.

| Profile | Tạo mẫu nếu chưa tồn tại | Mô phỏng thanh toán |
|---|---|---|
| dev | Có | Có |
| local | Có | Không |
| test | Không | Có |
| prod, production hoặc không chọn | Không | Không |

prod hoặc production vô hiệu hóa cả hai tính năng kể cả khi kết hợp với dev. Không tái sử dụng database dev cho production vì tắt seed sẽ không xóa các tài khoản đã tạo. Đặt mật khẩu mạnh và cấu hình HTTPS khi triển khai.

| Username | Email | Mật khẩu mẫu | Role |
|---|---|---|---|
| admin | admin@mupihome.test | 123456 | ADMIN |
| user | user@mupihome.test | 123456 | CUSTOMER |

## 2. Phiên và Swagger

1. Gọi GET /api/auth/session. Sao chép giá trị csrf, mở Authorize và nhập vào ô CSRF. Cookie JSESSIONID được trình duyệt lưu tự động cùng origin.
2. Gọi POST /api/auth/login với JSON dưới đây. Cũng có thể thay username bằng email. Không thêm tiền tố Bearer.
3. Sau đăng nhập hoặc đăng ký, phiên thay đổi. Gọi lại GET /api/auth/session, cập nhật CSRF trong Authorize rồi thử GET /api/auth/me. Dùng cùng trình duyệt cho các yêu cầu tiếp theo. Đăng xuất hoặc đổi mật khẩu sẽ hủy phiên.
4. Gọi GET /api/admin/dashboard/overview bằng user sẽ nhận 403. Dùng admin để kiểm tra báo cáo. Mở cửa sổ riêng nếu cần hai phiên cùng lúc.

```json
{"username":"user","password":"123456"}
```

CSRF cần cho mọi POST, PUT, PATCH, DELETE, kể cả đăng nhập. 401 thường do phiên hết hạn. 403 có thể do thiếu quyền hoặc CSRF sai. 404 cũng được dùng khi khách cố đọc đơn của người khác. 409 thể hiện xung đột. 429 là giới hạn tần suất. OTP có hiệu lực 5 phút, tối đa 5 lần sai, mỗi email được gửi lại sau 60 giây. SMTP và Google dùng cấu hình riêng đang có. Bộ đếm và OTP giữ trong bộ nhớ từng instance.

## 3. Đặt phòng và thanh toán

Chọn một ngày trong tương lai. Gửi dữ liệu dưới đây đến POST /api/availability/check, POST /api/pricing/calculate, sau đó POST /api/bookings. Hai API đầu chỉ cần roomId, rentalType, checkIn, checkOut, guests và promotionCode nếu áp dụng.

```json
{
  "roomId": 8,
  "rentalType": "THREE_HOURS",
  "checkIn": "2031-05-02T09:00:00+07:00",
  "checkOut": "2031-05-02T12:00:00+07:00",
  "guests": 2,
  "customerName": "Nguyễn An",
  "phone": "0900000000",
  "email": "guest@example.test"
}
```

- Dùng data.id trả về làm bookingId. Gọi lại cùng lịch sẽ nhận 409. GET /api/bookings/{bookingId}/hold-status trả holdSeconds. GET /api/bookings/{bookingId}/invoice trả giá và giao dịch.
- POST /api/payments/create nhận {"bookingId":1} và header Idempotency-Key có giá trị riêng cho lần thanh toán. Thay 1 bằng ID thực. Gửi lại cùng khóa và đơn để nhận lại giao dịch cũ.
- Dùng data.id của giao dịch làm paymentId cho POST /api/dev/payments/{paymentId}/simulate-success. Để thử thất bại, dùng simulate-failure rồi POST /api/payments/{paymentId}/retry với khóa mới khi còn hạn. Admin có thể ghi nhận tiền thu qua POST /api/admin/payments/{id}/confirm.
- POST /api/admin/payments/{id}/refund nhận {"amount":10000,"reason":"Điều chỉnh tiền phòng"}. Tổng hoàn không vượt tiền đã thu. Sau hủy đơn hoặc giảm giá, admin kiểm tra balance âm và ghi nhận hoàn riêng.
- Kiểm tra khoảng thời gian ở GET /api/availability/rooms/8/calendar. Dùng ISO 8601 có offset. Khi tự ghép query string, mã hóa dấu cộng thành %2B hoặc dùng UTC với Z.
- GET /api/rooms/search?guests=2&page=0&size=10 trả trang kết quả. Khi tìm phòng trống, thêm checkIn, checkOut và rentalType. Giá tìm kiếm là giá niêm yết. Báo giá chính xác qua pricing/calculate. lang=en hoặc Accept-Language chọn bản dịch, thiếu bản dịch dùng nội dung tiếng Việt gốc. radius tính theo km.
- GET /api/admin/calendar/timeline dùng from, to, roomId, propertyId, status. GET /api/admin/reports/revenue dùng fromDate, toDate dạng YYYY-MM-DD tính cả ngày cuối, groupBy, roomId, propertyId và city. Mặc định từ đầu tháng đến hôm nay. Thêm /export ở revenue, bookings và payments để lấy CSV UTF-8.

## 4. Quy tắc và enum

| Nhóm | Giá trị và cách tính |
|---|---|
| Tài khoản | ADMIN, CUSTOMER. Trạng thái ACTIVE, INACTIVE, BLOCKED. Khóa tài khoản tăng auth_version để vô hiệu phiên cũ. |
| Cơ sở, phòng | ACTIVE, INACTIVE. Phòng có thêm MAINTENANCE. Xóa mềm phòng và cơ sở cho phép restore. PUT gửi đủ dữ liệu cần giữ. |
| Đặt chỗ | PENDING_PAYMENT → CONFIRMED → CHECKED_IN → CHECKED_OUT. Có thể CANCELLED trước khi nhận phòng theo chính sách. Quá hạn chuyển EXPIRED. NO_SHOW tồn tại trong enum cũ, chưa có thao tác riêng. |
| Thời gian | Asia/Ho_Chi_Minh, khoảng [nhận, trả), cộng cleaningMinutes của phòng. Giữ chỗ mặc định 10 phút theo mupi.hold-minutes, quét mỗi 30000 ms theo mupi.scheduler-ms. Kiểm tra hạn khi đặt và thu tiền. |
| Hình thức thuê | DAILY tính theo số đêm, tối đa 366 đêm, phụ thu sau dailyCheckOut. THREE_HOURS từ 3 đến 24 giờ tính thêm phần vượt 3 giờ. Giờ lẻ làm tròn lên. Cuối tuần là thứ bảy và chủ nhật. |
| Đổi đơn | Đổi lịch, đổi phòng và gia hạn tính lại giá, vô hiệu yêu cầu thu tiền cũ chưa xử lý. balance dương là còn thiếu, âm là cần đối soát hoàn. Xác nhận đơn thủ công cho phép trả sau. Không trả phòng nếu còn thiếu tiền. |
| Hủy | Đơn giữ chỗ còn hạn có thể hủy. Đơn đã xác nhận cho khách hủy trước checkIn trừ cancelHours của cơ sở, mặc định 0 giờ. |
| Giá và ưu đãi | VND, BigDecimal. daysOfWeek từ 1 đến 7, thứ hai đến chủ nhật. Ưu tiên priority cao hơn. PERCENT, FIXED. Phụ thu PER_BOOKING, PER_DAY, PER_HOUR, PER_GUEST. Phạm vi DAILY, THREE_HOURS, ALL. Giữ lượt theo đơn hợp lệ. |
| Thanh toán | PENDING, PAID tương ứng SUCCESS, FAILED, CANCELLED, REFUNDED. Hoàn một phần giữ PAID. Provider cũ có CASH, BANK_TRANSFER, VNPAY, MOMO. Hiện ghi CASH với gateway MOCK hoặc MANUAL. |
| Lịch | AVAILABLE, ON_HOLD, BOOKED, OCCUPIED, BLOCKED, CLEANING, MAINTENANCE. Lịch công khai chỉ hiện AVAILABLE hoặc UNAVAILABLE. Khóa lịch ACTIVE hoặc CANCELLED. |
| Báo cáo | DAY, WEEK, MONTH, YEAR. collected là tổng thu, refunded là tổng hoàn, netCash là hiệu số. revenue tính tại trả phòng theo số tiền đã thanh toán ròng đến mức giá đơn. Tăng trưởng null khi kỳ trước bằng 0. |
| Dịch | BRANCH, PROPERTY, ROOM, AMENITY, BANNER, PAGE, SURCHARGE, ROOM_PRICE. languageCode dùng mã ngôn ngữ viết thường. |
| Ảnh | multipart/form-data, file hoặc files, JPEG/PNG tối đa 5 MB mỗi ảnh và 10 file mỗi lượt. Gắn vào album qua mediaId, sắp xếp bằng danh sách ids của liên kết ảnh. Gỡ liên kết giữ ảnh gốc. |

## 5. Postman

Import MupiHome.postman_collection.json và localhost.postman_environment.json. Chọn môi trường MupiHome localhost và để cookie jar hoạt động. Collection lấy CSRF trước thao tác ghi. Chọn Authentication rồi đăng nhập. Đổi username trong environment để thử admin. Điền tham số và ID thực trước khi gọi. Request tạo đơn tự lưu bookingId và bookingCode. Tạo thanh toán lưu paymentId. Thay idempotencyKey khi thử thanh toán mới. Chỉ chạy từng thao tác có chủ đích vì collection có các lệnh thay đổi dữ liệu.

## 6. Chạy kiểm thử cách ly

Dùng PostgreSQL thử nghiệm riêng trên localhost và database tên mupi_integration. Không dùng database đang vận hành. Mặc định mvn test chỉ chạy unit test khi chưa khai báo MUPI_TEST_URL. Test HTTP cần Python 3, psql và PostgreSQL thử nghiệm ở cổng 56439. Tạo database trống một lần và dùng thông tin riêng của máy thử. Chạy lệnh từ thư mục dự án. Đặt biến DB_PASSWORD và PGPASSWORD cho đúng tài khoản thử trước khi thực hiện. Tránh để file cấu hình cá nhân trỏ ứng dụng thử về database thật.

```powershell
$env:PGHOST = '127.0.0.1'
$env:PGPORT = '56439'
$env:PGUSER = 'postgres'
$env:PGDATABASE = 'mupi_integration'
$env:DB_USERNAME = $env:PGUSER
$env:DB_URL = 'jdbc:postgresql://127.0.0.1:56439/mupi_integration'
$env:MUPI_TEST_URL = $env:DB_URL
$env:SPRING_PROFILES_ACTIVE = 'dev'
mvn package
java -jar target/mupihomebynyna-0.0.1-SNAPSHOT.jar --server.port=18089 --server.address=127.0.0.1
```

Trong terminal khác, đặt lại biến PGHOST, PGPORT, PGUSER, PGDATABASE và PGPASSWORD như trên. Đặt PSQL thành đường dẫn tới psql.exe nếu chưa có trong PATH. Chỉ tiếp tục khi phiên trên cổng 18089 đúng là bản thử nghiệm riêng.

```powershell
$env:MUPI_ALLOW_TEST_WRITES = 'yes'
python src/test/http/backend_integration.py
```

Script tạo tài khoản và đơn thử, điều chỉnh giờ trên chính đơn vừa tạo để thử hết hạn và check-in, giữ dữ liệu để kiểm tra. Chờ ít nhất 60 giây giữa hai lần chạy vì giới hạn đăng ký. Kết quả đã chạy và giới hạn còn lại nằm ở BACKEND_PROGRESS.md.