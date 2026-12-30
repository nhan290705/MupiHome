# MupiHome by NyNa — tiến độ backend

## Trạng thái

Đã đối chiếu 247 cặp HTTP method và đường dẫn theo yêu cầu với OpenAPI dev. Cả 247 đều có mặt. Tổng cộng 251 thao tác trên 210 mẫu URL, chia thành 31 nhóm. Bốn thao tác bổ sung là GET /api/auth/session, GET /api/branches, GET /api/admin/translations/{id} và GET /api/admin/holiday-surcharges/{id}.

Dùng [hướng dẫn kiểm thử](API_TEST_GUIDE.md) và [bảng endpoint](API_ENDPOINTS.md). Postman có hai file MupiHome.postman_collection.json và localhost.postman_environment.json.

| Giai đoạn | Hạng mục đã triển khai | Kiểm tra chính |
|---|---|---|
| 1 | Phiên, phân quyền, đăng nhập bằng username hoặc email, đăng ký, OTP, đổi mật khẩu, seed local/dev | Đăng nhập cả hai cách, xác minh OTP, giới hạn gửi lại và thử sai, chặn CUSTOMER vào admin |
| 2 | Danh mục, tìm kiếm, ảnh, tiện ích và bản dịch | Lọc giá, khu vực, sức chứa, album, ảnh sai định dạng, ngôn ngữ dự phòng |
| 3 | Kiểm tra lịch, tính giá, phụ thu, voucher, đặt phòng | Thuê ngày và 3 giờ, qua đêm, ưu đãi còn một lượt, snapshot giá |
| 4 | PESSIMISTIC_WRITE, SELECT FOR UPDATE, GiST, giữ chỗ, tác vụ định kỳ | Khách với khách, admin với khách, trùng khóa lịch, chèn trực tiếp vào PostgreSQL, hết hạn |
| 5 | Hồ sơ, thanh toán, hủy, thử lại, hoàn tiền, thông báo | Quyền sở hữu, hai xác nhận đồng thời, idempotency, hoàn một phần và vượt mức |
| 6 | CRUD quản trị, giá, ảnh, lịch và đơn thủ công | Thêm, sửa, xóa mềm, khôi phục, chặn vô hiệu hóa khi còn đơn, đổi phòng, đổi lịch, gia hạn |
| 7 | Lịch theo khoảng, dashboard và báo cáo | Nhận, trả phòng, doanh thu sau hoàn tiền, đối chiếu và xuất CSV |
| 8 | Đánh giá, yêu thích, thông báo, dịch và audit | Chặn trùng, phản hồi, kiểm duyệt, fallback về dữ liệu gốc |
| 9 | Swagger, kiểm thử và tài liệu | Maven package, PostgreSQL riêng, HTTP, bảng API và Postman |

## Migration mới

| File | Thay đổi |
|---|---|
| V3__accounts.sql | Username duy nhất không phân biệt hoa thường và URL avatar |
| V4__catalog.sql | Slug phòng, chính sách, giá cuối tuần, thời gian dọn, ảnh, yêu thích, thông báo, nhật ký, ẩn và xóa mềm |
| V5__reservations.sql | btree_gist, room_schedule, trigger dùng chung cho bookings và room_blocks, busy, giới hạn ưu đãi, payment_history, refunds, balances |
| V6__public_catalog.sql | View danh mục, tổng hợp đánh giá và chỉ mục tra cứu |
| V7__finance.sql | View sự kiện thu và hoàn tiền cùng chỉ mục thời gian |

Giữ nguyên V0–V2. Flyway chạy khi khởi động. Không dùng clean hoặc reset. Tài khoản kết nối cần có quyền cài btree_gist hoặc DBA cài sẵn trong database. Nếu đã có đơn hoặc khóa phòng chồng lấn, hay nhiều giao dịch PENDING trên một đơn, kiểm tra và xử lý nghiệp vụ trước khi nâng cấp. Migration có thể dừng để bảo toàn dữ liệu. V5 chuyển giữ chỗ đã quá hạn thành EXPIRED. PostgreSQL riêng đã chạy được từ đầu V0–V7 và khởi động lại nhiều lần.

## Kết quả

- Maven package thành công với JDK 17 trên bản backend dùng để kiểm tra. 12 test JUnit qua, 0 lỗi, 0 bỏ qua. Gồm 7 PricingTest, 3 RecoveryTest và 2 BookingIntegrationTest.
- Tách hoàn toàn PostgreSQL 18 thử nghiệm tại 127.0.0.1 cổng 56439. Không chạy migration hoặc test ghi lên database cá nhân.
- 151/151 thao tác GET trả 200 với phiên và dữ liệu phù hợp. Đây là kiểm tra phản hồi HTTP. Các luồng ghi chính có kiểm tra trạng thái và kết quả trong src/test/http/backend_integration.py.
- Gửi 10 yêu cầu HTTP từ 10 tài khoản riêng cho một phòng và một khung giờ. Đúng 1 HTTP 201, 9 HTTP 409, chỉ 1 đơn giữ chỗ. Admin khóa lịch và khách đặt cùng lúc trả 201 và 409. Không có khoảng trùng trong room_schedule. PostgreSQL từ chối chèn khóa trùng trực tiếp.
- Hai xác nhận cùng giao dịch trả 200 và 409. Chỉ có một dòng lịch sử PAID. Kiểm tra giữ chỗ hết hạn, thanh toán lại, từ chối hoàn vượt mức và voucher cạnh tranh đều qua.
- Database mới ở profile production có 0 user sau khởi động và không có /api/dev/** trên OpenAPI. Không dùng chung database dev với production.
- Phiên kiểm thử có cả kiểm tra HTTP và JUnit sau khi ghép các module. Không có biên bản JUnit riêng cho từng giai đoạn đầu.

## Giới hạn và việc cần xác minh

- 9 cơ sở, 61 phòng và 404 ảnh phòng trong seed. Chỉ phòng 8 và 61 có max_guests, đều là 2 khách. Cần điền giới hạn thật cho 59 phòng còn lại trước khi cho đặt. Không suy từ giường. Chỉ một cơ sở có đủ tọa độ ở seed. Danh sách banner và nổi bật có thể trống.
- Đã thử OTP bằng mail sender giả lập. Chưa gửi email thật, đăng nhập OAuth bên ngoài, chạy Docker hoặc chạy Collection trong ứng dụng Postman. Chưa kiểm tra mọi tổ hợp tham số và từng nhánh ghi của 100 thao tác ngoài GET.
- Thanh toán mô phỏng và ghi nhận thủ công. Hoàn tiền là bút toán nội bộ. Không gọi cổng ngân hàng. CSV UTF-8 dùng được với Excel, chưa có file XLSX riêng.
- Tận dụng JDBC cùng JPA. Các projection động dùng RowMapper và Map chung. Một số thao tác quản trị, danh mục và báo cáo dùng DTO phản hồi chung, ví dụ Swagger ở mức nhóm và schema object. Chưa có kiểu Java và ví dụ chi tiết riêng cho mọi biến thể phản hồi.
- Lịch sử công suất dùng giờ nhận/trả thực tế và khoảng khóa lưu trong room_blocks. Số phòng có thể kinh doanh dựa trên trạng thái vận hành hiện có vì dữ liệu cũ thiếu lịch sử bật/tắt. Khi có hoàn tiền sau trả phòng, doanh thu kỳ trả phòng được điều chỉnh, dòng tiền hoàn nằm ở kỳ thực hoàn.
- Chính sách tạm áp dụng có ghi trong API_TEST_GUIDE.md. Kiểm tra lại thời gian làm tròn, chính sách hủy, đổi giá và hoàn tiền trước khi dùng thực tế.
- Giữ nguyên frontend, cấu hình cá nhân và ảnh cũ. Không tự commit hoặc push.