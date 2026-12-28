# MupiHome by NyNa

## Chạy bản demo trên máy mới

Cài Git LFS và Docker Desktop có Docker Compose. Mở Docker Desktop. Chạy `git lfs install` trước khi clone, sau đó mở terminal ở thư mục chứa pom.xml và chạy

```sh
git lfs pull
docker compose up --build
```

Mở http://localhost:8080/ để thử controller. Đây là trang chào, chưa có giao diện duyệt phòng. PostgreSQL 18 chạy trong mạng Docker, dữ liệu giữ ở volume pgdata. Dùng `docker compose down` để dừng mà vẫn giữ dữ liệu. Nếu cổng 8080 bận, đặt biến MUPI_PORT thành 8081 trước khi chạy. Cấu hình Compose chỉ dùng cho demo cục bộ.

## Chạy trong IntelliJ với PostgreSQL riêng

1. Cài JDK 17, mở pom.xml và chọn Reload All Maven Projects.
2. Tạo database PostgreSQL trống tên `mupihome` và cấp quyền tạo bảng trong schema public cho tài khoản sử dụng.
3. Sao chép `mupihome-local.properties.example` thành `mupihome-local.properties` ở gốc dự án. Điền mật khẩu của máy mình. Có thể dùng biến môi trường DB_URL, DB_USERNAME, DB_PASSWORD thay cho file này.
4. Chạy `com.homestay.MupiHomeApplication` từ gốc dự án. Không cần chạy SQL thủ công.

## Database

Flyway tự chạy V0 (20 bảng) rồi V1 (dữ liệu mẫu tháng 12/2026) trên database trống. Hibernate kiểm tra ánh xạ sau khi migrate. Chạy lần sau chỉ áp dụng phiên bản mới. Tránh sửa V0 và V1 đã áp dụng. Đặt thay đổi tiếp theo ở `src/main/resources/db/migration/V2__ten_thay_doi.sql`.

```sql
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT count(*) FROM rooms; -- 61
SELECT count(*) FROM room_images; -- 404
```

Với database cũ đã có bảng nhưng chưa có lịch sử, ứng dụng sẽ dừng để tránh nhận nhầm schema. Chỉ baseline sau khi đối chiếu cả cấu trúc và dữ liệu. Không trỏ bản demo vào database production vì V1 chứa dữ liệu mẫu.

## Ảnh và Git

Thư mục uploads đi cùng mã nguồn qua Git LFS (khoảng 4,16 GB). Máy push cần chạy `git lfs install` trước khi thêm ảnh. Kiểm tra `git lfs ls-files` sau khi stage và xác nhận hạn mức LFS của máy chủ. Chỉ chia sẻ ảnh khi có quyền. Không commit file mật khẩu. 507 đường dẫn trỏ đến JPEG dưới uploads, 6 tệp trong review chưa có bản ghi. Docker chỉ gắn thư mục này ở chế độ đọc. Flyway không tải ảnh và ứng dụng chưa cung cấp API phục vụ ảnh.
