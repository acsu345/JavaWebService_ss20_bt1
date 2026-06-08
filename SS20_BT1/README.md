# Báo cáo: Hệ thống Quản lý Nhân sự - Module Xác thực & Bảo mật API (JWT)

## 1. Phân tích Access Token và Refresh Token

### Access Token
- **Mục đích:** Là token dùng để chứng thực và cấp quyền cho các request gửi đến các API tài nguyên (Resource APIs). Nó chứa các thông tin (claims) về định danh người dùng và danh sách quyền hạn (roles).
- **Vòng đời:** Ngắn (thường từ 15 phút đến 1 giờ) để giảm thiểu rủi ro nếu bị lộ. Trong dự án này được cấu hình là 15 phút.
- **Lưu trữ:** Thường được lưu ở bộ nhớ tạm (Memory/State) của ứng dụng Client hoặc Cookie (HttpOnly) để đảm bảo an toàn.

### Refresh Token
- **Mục đích:** Dùng để xin cấp lại một Access Token mới khi Access Token cũ hết hạn mà không yêu cầu người dùng phải đăng nhập lại.
- **Vòng đời:** Dài (từ vài ngày đến vài tuần). Trong dự án này là 7 ngày.
- **Lưu trữ:** Cần được lưu trữ an toàn hơn Access Token, lý tưởng nhất là trong Cookie (HttpOnly, Secure) để tránh bị tấn công XSS.

## 2. Rủi ro và Cơ chế Phòng ngự với bảng Token (revoked flag)

### Rủi ro khi bị lộ Token:
- Nếu kẻ tấn công có được **Access Token**, chúng có thể giả mạo người dùng để truy cập API cho đến khi token hết hạn.
- Nếu kẻ tấn công có được **Refresh Token**, chúng có thể duy trì quyền truy cập lâu dài bằng cách liên tục đổi lấy Access Token mới.

### Cách thiết kế bảng Token và cờ `revoked` giúp phòng ngự:
- **Kiểm soát trạng thái:** Thay vì chỉ dựa vào tính hợp lệ của chữ ký và thời gian (Stateless), hệ thống bắt buộc kiểm tra trạng thái trong cơ sở dữ liệu.
- **Vô hiệu hóa tức thì (Logout/Revoke):** Khi người dùng đăng xuất hoặc khi phát hiện nghi ngờ, hệ thống sẽ đánh dấu `revoked = true` cho token đó trong DB. Bộ lọc `JwtAuthenticationFilter` sẽ từ chối mọi request mang token đã bị thu hồi, ngay cả khi nó vẫn còn hạn về mặt thời gian trên chuỗi JWT.
- **Audit và Truy vết:** Việc lưu trữ token vào DB giúp quản trị viên có thể theo dõi danh sách các phiên làm việc và chủ động thu hồi bất kỳ phiên nào nếu cần thiết.

## 3. Sử dụng Java Stream API
Trong dự án này, Java Stream API được áp dụng triệt để:
- Trích xuất danh sách quyền hạn từ Entity `Employee`.
- Chuyển đổi Roles thành danh sách String để nhúng vào JWT Payload.
- Lặp qua danh sách Token để cập nhật trạng thái `revoked` và `expired` hàng loạt khi thực hiện đăng xuất.
