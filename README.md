# ChatApp - Chức năng Kết bạn (Friend Request)

Bài tập tuần: giao diện Java Swing cho chức năng **gửi và chấp nhận lời mời kết bạn** trong project cuối kỳ *Desktop Chat System*.

- **Sinh viên:** <Họ và tên> - <MSSV>
- **Lớp / Môn học:** <Tên lớp> - <Tên môn>

## Chức năng

- **Thêm bạn:** tìm người dùng theo tên hoặc `@username` (không phân biệt dấu), kèm lời nhắn (tối đa 100 ký tự), gửi lời mời và thu hồi lời mời.
- **Lời mời:** xem danh sách lời mời nhận được, **Chấp nhận** hoặc **Từ chối** (có hộp thoại xác nhận).
- **Bạn bè:** xem danh sách bạn bè, số lượng trên tab tự cập nhật.
- Thông báo thành công/lỗi hiển thị ở thanh dưới cửa sổ.

> Dữ liệu hiện là dữ liệu mẫu trong bộ nhớ, chưa kết nối server/database.

## Yêu cầu

- JDK 8 trở lên (không cần thư viện ngoài, chỉ dùng Java Swing).

## Cách chạy

**Dùng IDE (NetBeans / IntelliJ / Eclipse):** mở project, chạy class `FriendRequestFrame`.

**Dùng dòng lệnh:**

```bash
javac -encoding UTF-8 FriendRequestFrame.java
java FriendRequestFrame
```

## Cấu trúc thư mục

```
.
├── FriendRequestFrame.java   # Source code màn hình Kết bạn
├── screenshots/              # Ảnh chụp giao diện đã cài đặt
├── git_log.txt               # Git commit log
├── AI_usage_declaration.txt  # Khai báo sử dụng AI
└── README.md
```

## Screenshots

Các ảnh chụp giao diện nằm trong thư mục `screenshots/` (tìm kiếm, gửi/thu hồi lời mời, chấp nhận/từ chối, danh sách bạn bè, các trạng thái báo lỗi).

## Khai báo sử dụng AI

Một phần mã nguồn được tham khảo và tạo khung bằng Claude (Anthropic). Chi tiết xem trong `AI_usage_declaration.txt`.