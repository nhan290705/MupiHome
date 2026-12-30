# Danh mục API MupiHome

OpenAPI của profile dev có 251 thao tác gồm 247 mục yêu cầu và 4 đường dẫn bổ sung. Dấu * ở tên tham số thể hiện bắt buộc. Gọi GET /api/auth/session để lấy mã X-CSRF-TOKEN trước khi ghi. Các mã lỗi và ví dụ JSON có trên Swagger. Xem API_TEST_GUIDE.md để chạy thử.

| STT | Module | HTTP Method | Endpoint | Mô tả chức năng | Role được phép sử dụng | Request | Response | Trạng thái triển khai |
|---:|---|---|---|---|---|---|---|---|
| 1 | Authentication | GET | `/api/auth/session` | Lấy mã CSRF và trạng thái phiên | Công khai | — | 200 JSON cũ | Đã gọi 200 |
| 2 | Authentication | POST | `/api/auth/login` | Đăng nhập bằng username hoặc email | Công khai | Login | 200 JSON cũ | Có trên Swagger |
| 3 | Authentication | PUT | `/api/auth/change-password` | Đổi mật khẩu | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Change | 204 không có body | Có trên Swagger |
| 4 | Authentication | POST | `/api/auth/forgot-password` | Gửi OTP | Công khai | EmailInput | 202 không có body | Có trên Swagger |
| 5 | Authentication | POST | `/api/auth/logout` | Đăng xuất | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | — | 204 không có body | Có trên Swagger |
| 6 | Authentication | GET | `/api/auth/me` | Thông tin đăng nhập | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | — | 200 JSON cũ | Đã gọi 200 |
| 7 | Authentication | POST | `/api/auth/register` | Đăng ký khách hàng | Công khai | Signup | 201 JSON cũ | Có trên Swagger |
| 8 | Authentication | POST | `/api/auth/reset-password` | Đặt lại mật khẩu | Công khai | Reset | 204 không có body | Có trên Swagger |
| 9 | Authentication | POST | `/api/auth/verify-otp` | Xác minh OTP | Công khai | Verify | 200 JSON cũ | Có trên Swagger |
| 10 | Amenity | GET | `/api/amenities` | Tiện ích đang hoạt động | Công khai | — | 200 JSON cũ | Đã gọi 200 |
| 11 | Availability | POST | `/api/availability/check` | Kiểm tra phòng trống | Công khai, đăng nhập nếu dùng mã | Stay | 200 JSON data | Có trên Swagger |
| 12 | Availability | GET | `/api/availability/properties/{propertyId}` | Phòng trống theo cơ sở | Công khai | propertyId*, keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 13 | Availability | GET | `/api/availability/rooms/{roomId}` | Kiểm tra thời gian thuê | Công khai | roomId*, checkIn*, checkOut*, guests, rentalType | 200 JSON data | Đã gọi 200 |
| 14 | Availability | GET | `/api/availability/rooms/{roomId}/calendar` | Lịch trống công khai | Công khai | roomId*, from, to | 200 JSON data | Đã gọi 200 |
| 15 | Availability | GET | `/api/availability/rooms/{roomId}/time-slots` | Lịch trống công khai | Công khai | roomId*, from, to | 200 JSON data | Đã gọi 200 |
| 16 | Availability | GET | `/api/availability/search` | Tìm phòng trống | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 17 | Availability | GET | `/api/properties/{slug}/availability` | Tra lịch trống cơ sở | Công khai | slug*, keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 18 | Availability | GET | `/api/rooms/{slug}/availability` | Kiểm tra thời gian thuê | Công khai | slug*, checkIn*, checkOut*, guests, rentalType | 200 JSON data | Đã gọi 200 |
| 19 | Availability | GET | `/api/rooms/{slug}/calendar` | Lịch trống công khai | Công khai | slug*, from, to | 200 JSON data | Đã gọi 200 |
| 20 | Booking | GET | `/api/bookings` | Đơn của tôi | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size, status | 200 JSON data | Đã gọi 200 |
| 21 | Booking | POST | `/api/bookings` | Tạo đơn và giữ phòng | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Reservation | 201 JSON data | Có trên Swagger |
| 22 | Booking | GET | `/api/bookings/code/{bookingCode}` | Tìm đơn theo mã | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingCode* | 200 JSON data | Đã gọi 200 |
| 23 | Booking | GET | `/api/bookings/{bookingId}` | Chi tiết đơn | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId* | 200 JSON data | Đã gọi 200 |
| 24 | Booking | POST | `/api/bookings/{bookingId}/cancel` | Hủy đơn | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId*, Note | 200 JSON data | Có trên Swagger |
| 25 | Booking | GET | `/api/bookings/{bookingId}/hold-status` | Thời gian giữ còn lại | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId* | 200 JSON data | Đã gọi 200 |
| 26 | Booking | GET | `/api/bookings/{bookingId}/invoice` | Phiếu thanh toán | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId* | 200 JSON data | Đã gọi 200 |
| 27 | Booking | GET | `/api/bookings/{bookingId}/payment` | Thanh toán của đơn | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId* | 200 JSON data | Đã gọi 200 |
| 28 | Booking | POST | `/api/bookings/{bookingId}/rebook` | Đặt lại theo lịch mới | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId*, Dates | 201 JSON data | Có trên Swagger |
| 29 | Booking | GET | `/api/bookings/{bookingId}/status` | Trạng thái đơn | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId* | 200 JSON data | Đã gọi 200 |
| 30 | Favorite | GET | `/api/favorites` | Phòng yêu thích | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 31 | Favorite | DELETE | `/api/favorites/rooms/{roomId}` | Bỏ lưu | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | roomId* | 200 JSON data | Có trên Swagger |
| 32 | Favorite | POST | `/api/favorites/rooms/{roomId}` | Lưu phòng | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | roomId* | 200 JSON data | Có trên Swagger |
| 33 | Favorite | GET | `/api/favorites/rooms/{roomId}/status` | Kiểm tra yêu thích | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | roomId* | 200 JSON data | Đã gọi 200 |
| 34 | Homepage | GET | `/api/home` | Dữ liệu trang chủ | Công khai | — | 200 JSON data | Đã gọi 200 |
| 35 | Homepage | GET | `/api/home/amenities` | Tiện ích | Công khai | — | 200 JSON data | Đã gọi 200 |
| 36 | Homepage | GET | `/api/home/banners` | Ảnh bìa | Công khai | — | 200 JSON data | Đã gọi 200 |
| 37 | Homepage | GET | `/api/home/featured-properties` | Cơ sở nổi bật | Công khai | — | 200 JSON data | Đã gọi 200 |
| 38 | Homepage | GET | `/api/home/featured-rooms` | Phòng nổi bật | Công khai | — | 200 JSON data | Đã gọi 200 |
| 39 | Homepage | GET | `/api/home/promotions` | Ưu đãi hiện hành | Công khai | — | 200 JSON data | Đã gọi 200 |
| 40 | Homepage | GET | `/api/home/reviews` | Đánh giá gần đây | Công khai | — | 200 JSON data | Đã gọi 200 |
| 41 | Notification | GET | `/api/notifications` | Thông báo của tôi | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 42 | Notification | PATCH | `/api/notifications/read-all` | Đọc tất cả | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | — | 200 JSON data | Có trên Swagger |
| 43 | Notification | GET | `/api/notifications/unread-count` | Đếm chưa đọc | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | — | 200 JSON data | Đã gọi 200 |
| 44 | Notification | DELETE | `/api/notifications/{id}` | Xóa thông báo | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | id* | 200 JSON data | Có trên Swagger |
| 45 | Notification | PATCH | `/api/notifications/{id}/read` | Đánh dấu đã đọc | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | id* | 200 JSON data | Có trên Swagger |
| 46 | Payment | POST | `/api/dev/payments/{paymentId}/simulate-failure` | Mô phỏng thất bại | Chủ giao dịch, chỉ dev/test | paymentId* | 200 JSON data | Có trên Swagger |
| 47 | Payment | POST | `/api/dev/payments/{paymentId}/simulate-success` | Mô phỏng thành công | Chủ giao dịch, chỉ dev/test | paymentId* | 200 JSON data | Có trên Swagger |
| 48 | Payment | GET | `/api/payments` | Giao dịch của tôi | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size, status | 200 JSON data | Đã gọi 200 |
| 49 | Payment | GET | `/api/payments/booking/{bookingId}` | Giao dịch theo đơn | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | bookingId*, page, size | 200 JSON data | Đã gọi 200 |
| 50 | Payment | POST | `/api/payments/create` | Tạo thanh toán | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Idempotency-Key*, Pay | 201 JSON data | Có trên Swagger |
| 51 | Payment | GET | `/api/payments/{paymentId}` | Chi tiết giao dịch | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | paymentId* | 200 JSON data | Đã gọi 200 |
| 52 | Payment | POST | `/api/payments/{paymentId}/cancel` | Hủy thanh toán | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | paymentId* | 200 JSON data | Có trên Swagger |
| 53 | Payment | POST | `/api/payments/{paymentId}/retry` | Thử lại giao dịch thất bại | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | paymentId*, Idempotency-Key* | 200 JSON data | Có trên Swagger |
| 54 | Payment | GET | `/api/payments/{paymentId}/status` | Trạng thái giao dịch | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | paymentId* | 200 JSON data | Đã gọi 200 |
| 55 | Pricing | POST | `/api/pricing/calculate` | Tính giá lưu trú | Công khai, đăng nhập nếu dùng mã | Stay | 200 JSON data | Có trên Swagger |
| 56 | Pricing | GET | `/api/pricing/rooms/{roomId}` | Giá của phòng | Công khai | roomId* | 200 JSON data | Đã gọi 200 |
| 57 | Pricing | GET | `/api/pricing/rooms/{roomId}/daily` | Giá theo ngày | Công khai | roomId* | 200 JSON data | Đã gọi 200 |
| 58 | Pricing | GET | `/api/pricing/rooms/{roomId}/surcharges` | Phụ thu | Công khai | roomId* | 200 JSON data | Đã gọi 200 |
| 59 | Pricing | GET | `/api/pricing/rooms/{roomId}/three-hours` | Giá ba giờ | Công khai | roomId* | 200 JSON data | Đã gọi 200 |
| 60 | Pricing | POST | `/api/pricing/validate-promotion` | Kiểm tra mã và số tiền giảm | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Stay | 200 JSON data | Có trên Swagger |
| 61 | Promotion | GET | `/api/promotions` | Danh sách ưu đãi | Công khai | — | 200 JSON data | Đã gọi 200 |
| 62 | Promotion | GET | `/api/promotions/available` | Ưu đãi còn lượt | Công khai | propertyId, roomId, amount | 200 JSON data | Đã gọi 200 |
| 63 | Promotion | POST | `/api/promotions/validate` | Kiểm tra ưu đãi | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Stay | 200 JSON data | Có trên Swagger |
| 64 | Promotion | GET | `/api/promotions/{id}` | Chi tiết ưu đãi | Công khai | id* | 200 JSON data | Đã gọi 200 |
| 65 | Property | GET | `/api/branches` | Danh sách chi nhánh | Công khai | — | 200 JSON cũ | Đã gọi 200 |
| 66 | Property | GET | `/api/properties` | Tìm cơ sở | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON cũ | Đã gọi 200 |
| 67 | Property | GET | `/api/properties/cities` | Thành phố | Công khai | — | 200 JSON data | Đã gọi 200 |
| 68 | Property | GET | `/api/properties/map` | Danh sách trên bản đồ | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 69 | Property | GET | `/api/properties/nearby` | Cơ sở lân cận | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 70 | Property | GET | `/api/properties/{slug}` | Chi tiết cơ sở | Công khai | slug* | 200 JSON cũ | Đã gọi 200 |
| 71 | Property | GET | `/api/properties/{slug}/amenities` | Tiện ích | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 72 | Property | GET | `/api/properties/{slug}/images` | Album ảnh | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 73 | Property | GET | `/api/properties/{slug}/reviews` | Đánh giá | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 74 | Property | GET | `/api/properties/{slug}/rooms` | Phòng của cơ sở | Công khai | slug*, keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 75 | Review | POST | `/api/reviews` | Viết đánh giá | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Feedback | 201 JSON data | Có trên Swagger |
| 76 | Review | GET | `/api/reviews/me` | Đánh giá của tôi | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 77 | Review | GET | `/api/reviews/properties/{propertyId}` | Đánh giá theo cơ sở | Công khai | propertyId* | 200 JSON data | Đã gọi 200 |
| 78 | Review | GET | `/api/reviews/rooms/{roomId}` | Đánh giá theo phòng | Công khai | roomId* | 200 JSON data | Đã gọi 200 |
| 79 | Review | DELETE | `/api/reviews/{id}` | Gỡ đánh giá | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | id* | 200 JSON data | Có trên Swagger |
| 80 | Review | PUT | `/api/reviews/{id}` | Sửa đánh giá | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | id*, Feedback | 200 JSON data | Có trên Swagger |
| 81 | Room | GET | `/api/rooms` | Tìm phòng | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON cũ | Đã gọi 200 |
| 82 | Room | GET | `/api/rooms/featured` | Phòng nổi bật | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 83 | Room | GET | `/api/rooms/search` | Tìm phòng theo điều kiện | Công khai | keyword, city, branchSlug, propertySlug, roomCode, propertyId, guests, bedCount, minPrice, maxPrice, minArea, maxArea, featured, amenities, amenityIds, latitude, longitude, radius, checkIn, checkOut, rentalType, availableOnly, page, size, sort, limit, offset, lang | 200 JSON data | Đã gọi 200 |
| 84 | Room | GET | `/api/rooms/{slug}` | Chi tiết phòng theo slug hoặc ID | Công khai | slug* | 200 JSON cũ | Đã gọi 200 |
| 85 | Room | GET | `/api/rooms/{slug}/amenities` | Tiện ích | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 86 | Room | GET | `/api/rooms/{slug}/images` | Album ảnh | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 87 | Room | GET | `/api/rooms/{slug}/prices` | Bảng giá | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 88 | Room | GET | `/api/rooms/{slug}/reviews` | Đánh giá | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 89 | Room | GET | `/api/rooms/{slug}/similar` | Phòng cùng cơ sở | Công khai | slug* | 200 JSON data | Đã gọi 200 |
| 90 | User | GET | `/api/users/me` | Hồ sơ cá nhân | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | — | 200 JSON data | Đã gọi 200 |
| 91 | User | PUT | `/api/users/me` | Cập nhật hồ sơ | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Profile | 200 JSON data | Có trên Swagger |
| 92 | User | DELETE | `/api/users/me/avatar` | Gỡ ảnh đại diện | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | — | 200 JSON data | Có trên Swagger |
| 93 | User | PATCH | `/api/users/me/avatar` | Đổi ảnh đại diện | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | file | 200 JSON data | Có trên Swagger |
| 94 | User | GET | `/api/users/me/bookings` | Lịch sử đặt phòng | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 95 | User | GET | `/api/users/me/favorites` | Phòng yêu thích | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 96 | User | PUT | `/api/users/me/location` | Lưu vị trí được đồng ý | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | Location | 200 JSON data | Có trên Swagger |
| 97 | User | GET | `/api/users/me/payments` | Lịch sử thanh toán | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 98 | User | GET | `/api/users/me/reviews` | Đánh giá | CUSTOMER hoặc ADMIN, dữ liệu của phiên hiện tại | page, size | 200 JSON data | Đã gọi 200 |
| 99 | Admin Amenity | GET | `/api/admin/amenities` | Tìm tiện ích | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 100 | Admin Amenity | POST | `/api/admin/amenities` | Tạo tiện ích | ADMIN | AmenityForm | 201 JSON data | Có trên Swagger |
| 101 | Admin Amenity | DELETE | `/api/admin/amenities/{id}` | Xóa tiện ích | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 102 | Admin Amenity | GET | `/api/admin/amenities/{id}` | Chi tiết tiện ích | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 103 | Admin Amenity | PUT | `/api/admin/amenities/{id}` | Sửa tiện ích | ADMIN | id*, AmenityForm | 200 JSON data | Có trên Swagger |
| 104 | Admin Amenity | PATCH | `/api/admin/amenities/{id}/status` | Cập nhật trạng thái tiện ích | ADMIN | id*, Status | 200 JSON data | Có trên Swagger |
| 105 | Admin Audit Logs | GET | `/api/admin/audit-logs` | Tìm nhật ký | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 106 | Admin Audit Logs | GET | `/api/admin/audit-logs/{id}` | Chi tiết nhật ký | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 107 | Admin Booking | GET | `/api/admin/bookings` | Tìm kiếm đơn | ADMIN | page, size, keyword, status, propertyId, from, to | 200 JSON data | Đã gọi 200 |
| 108 | Admin Booking | POST | `/api/admin/bookings` | Tạo đơn thủ công | ADMIN | customerId*, Reservation | 201 JSON data | Có trên Swagger |
| 109 | Admin Booking | GET | `/api/admin/bookings/{id}` | Chi tiết đơn | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 110 | Admin Booking | PUT | `/api/admin/bookings/{id}` | Cập nhật đơn | ADMIN | id*, Reservation | 200 JSON data | Có trên Swagger |
| 111 | Admin Booking | POST | `/api/admin/bookings/{id}/cancel` | Hủy đơn | ADMIN | id*, Note | 200 JSON data | Có trên Swagger |
| 112 | Admin Booking | POST | `/api/admin/bookings/{id}/change-room` | Đổi phòng | ADMIN | id*, Transfer | 200 JSON data | Có trên Swagger |
| 113 | Admin Booking | POST | `/api/admin/bookings/{id}/check-in` | Nhận phòng | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 114 | Admin Booking | POST | `/api/admin/bookings/{id}/check-out` | Trả phòng | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 115 | Admin Booking | POST | `/api/admin/bookings/{id}/confirm` | Xác nhận trả sau | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 116 | Admin Booking | POST | `/api/admin/bookings/{id}/extend` | Gia hạn | ADMIN | id*, Extend | 200 JSON data | Có trên Swagger |
| 117 | Admin Booking | GET | `/api/admin/bookings/{id}/history` | Lịch sử thay đổi | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 118 | Admin Booking | GET | `/api/admin/bookings/{id}/invoice` | Phiếu thanh toán | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 119 | Admin Booking | POST | `/api/admin/bookings/{id}/notes` | Ghi chú nội bộ | ADMIN | id*, Note | 200 JSON data | Có trên Swagger |
| 120 | Admin Booking | GET | `/api/admin/bookings/{id}/payments` | Giao dịch của đơn | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 121 | Admin Booking | POST | `/api/admin/bookings/{id}/reschedule` | Đổi lịch | ADMIN | id*, Dates | 200 JSON data | Có trên Swagger |
| 122 | Admin Calendar | GET | `/api/admin/calendar` | Lịch tổng | ADMIN | roomId, propertyId, from, to, status | 200 JSON data | Đã gọi 200 |
| 123 | Admin Calendar | GET | `/api/admin/calendar/availability` | Khoảng trống | ADMIN | roomId, propertyId, from, to | 200 JSON data | Đã gọi 200 |
| 124 | Admin Calendar | GET | `/api/admin/calendar/properties/{propertyId}` | Lịch theo cơ sở | ADMIN | roomId, propertyId*, from, to, status | 200 JSON data | Đã gọi 200 |
| 125 | Admin Calendar | GET | `/api/admin/calendar/rooms/{roomId}` | Lịch của phòng | ADMIN | roomId*, propertyId, from, to, status | 200 JSON data | Đã gọi 200 |
| 126 | Admin Calendar | GET | `/api/admin/calendar/timeline` | Dòng thời gian | ADMIN | roomId, propertyId, from, to, status | 200 JSON data | Đã gọi 200 |
| 127 | Admin Calendar | GET | `/api/admin/room-blocks` | Danh sách khóa lịch | ADMIN | page, size, roomId | 200 JSON data | Đã gọi 200 |
| 128 | Admin Calendar | POST | `/api/admin/room-blocks` | Khóa lịch | ADMIN | Block | 201 JSON data | Có trên Swagger |
| 129 | Admin Calendar | POST | `/api/admin/room-blocks/bulk` | Khóa nhiều phòng | ADMIN | Blocks | 201 JSON data | Có trên Swagger |
| 130 | Admin Calendar | DELETE | `/api/admin/room-blocks/{id}` | Mở khóa lịch | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 131 | Admin Calendar | GET | `/api/admin/room-blocks/{id}` | Chi tiết khóa lịch | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 132 | Admin Calendar | PUT | `/api/admin/room-blocks/{id}` | Sửa lịch khóa | ADMIN | id*, Block | 200 JSON data | Có trên Swagger |
| 133 | Admin Calendar | GET | `/api/admin/rooms/{id}/calendar` | Lịch vận hành | ADMIN | id*, propertyId, from, to, status | 200 JSON data | Đã gọi 200 |
| 134 | Admin Customer | GET | `/api/admin/customers` | Tìm khách hàng | ADMIN | page, size, keyword, status | 200 JSON data | Đã gọi 200 |
| 135 | Admin Customer | GET | `/api/admin/customers/{id}` | Hồ sơ khách hàng | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 136 | Admin Customer | PUT | `/api/admin/customers/{id}` | Cập nhật khách hàng | ADMIN | id*, Profile | 200 JSON data | Có trên Swagger |
| 137 | Admin Customer | GET | `/api/admin/customers/{id}/bookings` | Lịch sử đặt phòng | ADMIN | id*, page, size | 200 JSON data | Đã gọi 200 |
| 138 | Admin Customer | PATCH | `/api/admin/customers/{id}/lock` | Khóa tài khoản | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 139 | Admin Customer | GET | `/api/admin/customers/{id}/payments` | Lịch sử thanh toán | ADMIN | id*, page, size | 200 JSON data | Đã gọi 200 |
| 140 | Admin Customer | GET | `/api/admin/customers/{id}/reviews` | Đánh giá | ADMIN | id*, page, size | 200 JSON data | Đã gọi 200 |
| 141 | Admin Customer | GET | `/api/admin/customers/{id}/statistics` | Thống kê khách hàng | ADMIN | id*, page, size | 200 JSON data | Đã gọi 200 |
| 142 | Admin Customer | PATCH | `/api/admin/customers/{id}/unlock` | Mở khóa tài khoản | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 143 | Admin Dashboard | GET | `/api/admin/dashboard/bookings` | Đơn đặt phòng | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 144 | Admin Dashboard | GET | `/api/admin/dashboard/cancellation-rate` | Tỷ lệ hủy | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 145 | Admin Dashboard | GET | `/api/admin/dashboard/customer-statistics` | Số khách | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 146 | Admin Dashboard | GET | `/api/admin/dashboard/expiring-holds` | Đơn sắp hết hạn | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 147 | Admin Dashboard | GET | `/api/admin/dashboard/occupancy` | Công suất | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 148 | Admin Dashboard | GET | `/api/admin/dashboard/overview` | Tổng quan | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 149 | Admin Dashboard | GET | `/api/admin/dashboard/payment-status` | Trạng thái thanh toán | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 150 | Admin Dashboard | GET | `/api/admin/dashboard/recent-bookings` | Đơn gần đây | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 151 | Admin Dashboard | GET | `/api/admin/dashboard/recent-payments` | Thanh toán gần đây | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 152 | Admin Dashboard | GET | `/api/admin/dashboard/rental-types` | Loại hình thuê | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 153 | Admin Dashboard | GET | `/api/admin/dashboard/revenue` | Doanh thu | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 154 | Admin Dashboard | GET | `/api/admin/dashboard/room-status` | Trạng thái phòng | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 155 | Admin Dashboard | GET | `/api/admin/dashboard/today-check-ins` | Nhận phòng hôm nay | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 156 | Admin Dashboard | GET | `/api/admin/dashboard/today-check-outs` | Trả phòng hôm nay | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 157 | Admin Dashboard | GET | `/api/admin/dashboard/top-properties` | Cơ sở doanh thu cao | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 158 | Admin Dashboard | GET | `/api/admin/dashboard/top-rooms` | Phòng được đặt nhiều | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 159 | Admin Fee | GET | `/api/admin/holiday-surcharges` | Tìm phụ thu | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 160 | Admin Fee | POST | `/api/admin/holiday-surcharges` | Tạo phụ thu | ADMIN | FeeForm | 201 JSON data | Có trên Swagger |
| 161 | Admin Fee | DELETE | `/api/admin/holiday-surcharges/{id}` | Xóa phụ thu | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 162 | Admin Fee | GET | `/api/admin/holiday-surcharges/{id}` | Chi tiết phụ thu | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 163 | Admin Fee | PUT | `/api/admin/holiday-surcharges/{id}` | Sửa phụ thu | ADMIN | id*, FeeForm | 200 JSON data | Có trên Swagger |
| 164 | Admin Media | GET | `/api/admin/media` | Danh sách ảnh | ADMIN | page, size | 200 JSON data | Đã gọi 200 |
| 165 | Admin Media | POST | `/api/admin/media/upload` | Tải lên một ảnh | ADMIN | file | 200 JSON data | Có trên Swagger |
| 166 | Admin Media | POST | `/api/admin/media/upload-multiple` | Tải lên nhiều ảnh | ADMIN | files | 200 JSON data | Có trên Swagger |
| 167 | Admin Media | DELETE | `/api/admin/media/{id}` | Gỡ ảnh không còn liên kết | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 168 | Admin Media | GET | `/api/admin/media/{id}` | Chi tiết ảnh | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 169 | Admin Payment | GET | `/api/admin/payments` | Đối soát thanh toán | ADMIN | page, size, bookingId, status | 200 JSON data | Đã gọi 200 |
| 170 | Admin Payment | GET | `/api/admin/payments/{id}` | Tra giao dịch | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 171 | Admin Payment | POST | `/api/admin/payments/{id}/confirm` | Xác nhận đã thu tiền | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 172 | Admin Payment | GET | `/api/admin/payments/{id}/history` | Lịch sử giao dịch | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 173 | Admin Payment | POST | `/api/admin/payments/{id}/refund` | Hoàn tiền | ADMIN | id*, Refund | 201 JSON data | Có trên Swagger |
| 174 | Admin Price | GET | `/api/admin/extra-hour-fees` | Giá thêm giờ | ADMIN | page, size | 200 JSON data | Đã gọi 200 |
| 175 | Admin Price | POST | `/api/admin/extra-hour-fees` | Đặt giá thêm giờ | ADMIN | PriceForm | 201 JSON data | Có trên Swagger |
| 176 | Admin Price | DELETE | `/api/admin/extra-hour-fees/{id}` | Gỡ phụ thu thêm giờ | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 177 | Admin Price | PUT | `/api/admin/extra-hour-fees/{id}` | Cập nhật giá thêm giờ | ADMIN | id*, PriceForm | 200 JSON data | Có trên Swagger |
| 178 | Admin Price | GET | `/api/admin/room-prices` | Tìm quy tắc giá | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 179 | Admin Price | POST | `/api/admin/room-prices` | Tạo quy tắc giá | ADMIN | PriceForm | 201 JSON data | Có trên Swagger |
| 180 | Admin Price | POST | `/api/admin/room-prices/bulk-update` | Áp dụng nhiều quy tắc | ADMIN | Prices | 200 JSON data | Có trên Swagger |
| 181 | Admin Price | DELETE | `/api/admin/room-prices/{id}` | Xóa quy tắc giá | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 182 | Admin Price | GET | `/api/admin/room-prices/{id}` | Chi tiết quy tắc giá | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 183 | Admin Price | PUT | `/api/admin/room-prices/{id}` | Sửa quy tắc giá | ADMIN | id*, PriceForm | 200 JSON data | Có trên Swagger |
| 184 | Admin Promotion | GET | `/api/admin/promotions` | Tìm mã ưu đãi | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 185 | Admin Promotion | POST | `/api/admin/promotions` | Tạo mã ưu đãi | ADMIN | PromoForm | 201 JSON data | Có trên Swagger |
| 186 | Admin Promotion | DELETE | `/api/admin/promotions/{id}` | Xóa mã ưu đãi | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 187 | Admin Promotion | GET | `/api/admin/promotions/{id}` | Chi tiết mã ưu đãi | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 188 | Admin Promotion | PUT | `/api/admin/promotions/{id}` | Sửa mã ưu đãi | ADMIN | id*, PromoForm | 200 JSON data | Có trên Swagger |
| 189 | Admin Promotion | GET | `/api/admin/promotions/{id}/statistics` | Thống kê ưu đãi | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 190 | Admin Promotion | PATCH | `/api/admin/promotions/{id}/status` | Cập nhật trạng thái mã ưu đãi | ADMIN | id*, Status | 200 JSON data | Có trên Swagger |
| 191 | Admin Promotion | GET | `/api/admin/promotions/{id}/usages` | Đơn dùng ưu đãi | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 192 | Admin Property | GET | `/api/admin/properties` | Tìm cơ sở | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 193 | Admin Property | POST | `/api/admin/properties` | Tạo cơ sở | ADMIN | PropertyForm | 201 JSON data | Có trên Swagger |
| 194 | Admin Property | DELETE | `/api/admin/properties/{id}` | Xóa cơ sở | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 195 | Admin Property | GET | `/api/admin/properties/{id}` | Chi tiết cơ sở | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 196 | Admin Property | PUT | `/api/admin/properties/{id}` | Sửa cơ sở | ADMIN | id*, PropertyForm | 200 JSON data | Có trên Swagger |
| 197 | Admin Property | GET | `/api/admin/properties/{id}/amenities` | Xem tiện ích cơ sở | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 198 | Admin Property | PUT | `/api/admin/properties/{id}/amenities` | Gán tiện ích cơ sở | ADMIN | id*, Ids | 200 JSON data | Có trên Swagger |
| 199 | Admin Property | GET | `/api/admin/properties/{id}/images` | Danh sách ảnh cơ sở | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 200 | Admin Property | POST | `/api/admin/properties/{id}/images` | Thêm ảnh cơ sở | ADMIN | id*, Image | 200 JSON data | Có trên Swagger |
| 201 | Admin Property | PUT | `/api/admin/properties/{id}/images/reorder` | Sắp xếp ảnh cơ sở | ADMIN | id*, Ids | 200 JSON data | Có trên Swagger |
| 202 | Admin Property | DELETE | `/api/admin/properties/{id}/images/{imageId}` | Gỡ ảnh cơ sở | ADMIN | id*, imageId* | 200 JSON data | Có trên Swagger |
| 203 | Admin Property | PATCH | `/api/admin/properties/{id}/images/{imageId}/cover` | Đặt ảnh bìa cơ sở | ADMIN | id*, imageId* | 200 JSON data | Có trên Swagger |
| 204 | Admin Property | PATCH | `/api/admin/properties/{id}/restore` | Khôi phục cơ sở | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 205 | Admin Property | GET | `/api/admin/properties/{id}/rooms` | Danh sách phòng | ADMIN | id*, page, size | 200 JSON data | Đã gọi 200 |
| 206 | Admin Property | PATCH | `/api/admin/properties/{id}/status` | Cập nhật trạng thái cơ sở | ADMIN | id*, Status | 200 JSON data | Có trên Swagger |
| 207 | Admin Refund | GET | `/api/admin/refunds` | Tìm hoàn tiền | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 208 | Admin Refund | GET | `/api/admin/refunds/{id}` | Chi tiết hoàn tiền | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 209 | Admin Report | GET | `/api/admin/reports/bookings` | Báo cáo Đơn đặt phòng | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 210 | Admin Report | GET | `/api/admin/reports/bookings/export` | Xuất CSV Đơn đặt phòng | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 CSV | Đã gọi 200 |
| 211 | Admin Report | GET | `/api/admin/reports/customers` | Báo cáo Khách hàng | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 212 | Admin Report | GET | `/api/admin/reports/occupancy` | Báo cáo Công suất | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 213 | Admin Report | GET | `/api/admin/reports/payments` | Báo cáo Thanh toán | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 214 | Admin Report | GET | `/api/admin/reports/payments/export` | Xuất CSV Thanh toán | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 CSV | Đã gọi 200 |
| 215 | Admin Report | GET | `/api/admin/reports/promotions` | Báo cáo Khuyến mãi | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 216 | Admin Report | GET | `/api/admin/reports/properties` | Báo cáo Cơ sở | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 217 | Admin Report | GET | `/api/admin/reports/revenue` | Báo cáo Doanh thu | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 218 | Admin Report | GET | `/api/admin/reports/revenue/export` | Xuất CSV Doanh thu | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 CSV | Đã gọi 200 |
| 219 | Admin Report | GET | `/api/admin/reports/rooms` | Báo cáo Phòng | ADMIN | fromDate, toDate, propertyId, roomId, city, groupBy | 200 JSON data | Đã gọi 200 |
| 220 | Admin Review | GET | `/api/admin/reviews` | Tìm đánh giá | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 221 | Admin Review | GET | `/api/admin/reviews/{id}` | Chi tiết đánh giá | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 222 | Admin Review | DELETE | `/api/admin/reviews/{id}/reply` | Gỡ trả lời | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 223 | Admin Review | POST | `/api/admin/reviews/{id}/reply` | Trả lời | ADMIN | id*, Note | 200 JSON data | Có trên Swagger |
| 224 | Admin Review | PUT | `/api/admin/reviews/{id}/reply` | Sửa trả lời | ADMIN | id*, Note | 200 JSON data | Có trên Swagger |
| 225 | Admin Review | PATCH | `/api/admin/reviews/{id}/visibility` | Ẩn hoặc hiện đánh giá | ADMIN | id*, Flag | 200 JSON data | Có trên Swagger |
| 226 | Admin Room | GET | `/api/admin/rooms` | Tìm phòng | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 227 | Admin Room | POST | `/api/admin/rooms` | Tạo phòng | ADMIN | RoomForm | 201 JSON data | Có trên Swagger |
| 228 | Admin Room | DELETE | `/api/admin/rooms/{id}` | Xóa phòng | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 229 | Admin Room | GET | `/api/admin/rooms/{id}` | Chi tiết phòng | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 230 | Admin Room | PUT | `/api/admin/rooms/{id}` | Sửa phòng | ADMIN | id*, RoomForm | 200 JSON data | Có trên Swagger |
| 231 | Admin Room | GET | `/api/admin/rooms/{id}/amenities` | Xem tiện ích phòng | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 232 | Admin Room | PUT | `/api/admin/rooms/{id}/amenities` | Gán tiện ích phòng | ADMIN | id*, Ids | 200 JSON data | Có trên Swagger |
| 233 | Admin Room | GET | `/api/admin/rooms/{id}/bookings` | Lịch sử đặt phòng | ADMIN | id*, page, size | 200 JSON data | Đã gọi 200 |
| 234 | Admin Room | POST | `/api/admin/rooms/{id}/duplicate` | Sao chép phòng | ADMIN | id* | 201 JSON data | Có trên Swagger |
| 235 | Admin Room | PATCH | `/api/admin/rooms/{id}/featured` | Đánh dấu nổi bật | ADMIN | id*, Flag | 200 JSON data | Có trên Swagger |
| 236 | Admin Room | GET | `/api/admin/rooms/{id}/images` | Danh sách ảnh phòng | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 237 | Admin Room | POST | `/api/admin/rooms/{id}/images` | Thêm ảnh phòng | ADMIN | id*, Image | 200 JSON data | Có trên Swagger |
| 238 | Admin Room | PUT | `/api/admin/rooms/{id}/images/reorder` | Sắp xếp ảnh phòng | ADMIN | id*, Ids | 200 JSON data | Có trên Swagger |
| 239 | Admin Room | DELETE | `/api/admin/rooms/{id}/images/{imageId}` | Gỡ ảnh phòng | ADMIN | id*, imageId* | 200 JSON data | Có trên Swagger |
| 240 | Admin Room | PATCH | `/api/admin/rooms/{id}/images/{imageId}/cover` | Đặt ảnh bìa phòng | ADMIN | id*, imageId* | 200 JSON data | Có trên Swagger |
| 241 | Admin Room | PATCH | `/api/admin/rooms/{id}/restore` | Khôi phục phòng | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 242 | Admin Room | GET | `/api/admin/rooms/{id}/statistics` | Thống kê phòng | ADMIN | id*, fromDate, toDate | 200 JSON data | Đã gọi 200 |
| 243 | Admin Room | PATCH | `/api/admin/rooms/{id}/status` | Cập nhật trạng thái phòng | ADMIN | id*, Status | 200 JSON data | Có trên Swagger |
| 244 | Admin Room | GET | `/api/admin/rooms/{roomId}/blocks` | Khóa lịch phòng | ADMIN | roomId*, page, size | 200 JSON data | Đã gọi 200 |
| 245 | Admin Room | GET | `/api/admin/rooms/{roomId}/prices` | Quy tắc của phòng | ADMIN | roomId*, page, size | 200 JSON data | Đã gọi 200 |
| 246 | Admin Translation | GET | `/api/admin/translations` | Tìm bản dịch | ADMIN | page, size, keyword | 200 JSON data | Đã gọi 200 |
| 247 | Admin Translation | POST | `/api/admin/translations` | Tạo bản dịch | ADMIN | TranslationForm | 201 JSON data | Có trên Swagger |
| 248 | Admin Translation | GET | `/api/admin/translations/{entityType}/{entityId}` | Tra bản dịch | ADMIN | entityType*, entityId* | 200 JSON data | Đã gọi 200 |
| 249 | Admin Translation | DELETE | `/api/admin/translations/{id}` | Xóa bản dịch | ADMIN | id* | 200 JSON data | Có trên Swagger |
| 250 | Admin Translation | GET | `/api/admin/translations/{id}` | Chi tiết bản dịch | ADMIN | id* | 200 JSON data | Đã gọi 200 |
| 251 | Admin Translation | PUT | `/api/admin/translations/{id}` | Sửa bản dịch | ADMIN | id*, TranslationForm | 200 JSON data | Có trên Swagger |
