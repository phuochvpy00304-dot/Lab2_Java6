# Lab2DB - Database Documentation

## Cấu trúc Database

Database được thiết kế theo chuẩn **3NF (Third Normal Form)** với 3 bảng chính:

### 1. Bảng Users
Lưu thông tin người dùng
- `username` (PK): Tên đăng nhập (email)
- `password`: Mật khẩu đã mã hóa (BCrypt)
- `enabled`: Trạng thái kích hoạt tài khoản

### 2. Bảng Roles
Lưu danh sách vai trò trong hệ thống
- `id` (PK): Mã vai trò (ROLE_USER, ROLE_ADMIN, etc.)
- `name`: Tên vai trò hiển thị

### 3. Bảng UserRoles
Bảng trung gian - Quan hệ nhiều-nhiều giữa Users và Roles
- `id` (PK): Identity tự tăng
- `username` (FK): Tham chiếu đến Users
- `role_id` (FK): Tham chiếu đến Roles
- Constraint: Unique(username, role_id) - Tránh trùng lặp

## Mối quan hệ

```
Users (1) ----< (N) UserRoles (N) >---- (1) Roles
```

- Một User có thể có nhiều Roles
- Một Role có thể được gán cho nhiều Users

## Dữ liệu mẫu

### Users (Password: 123)
- user@gmail.com → ROLE_USER
- admin@gmail.com → ROLE_ADMIN
- both@gmail.com → ROLE_USER, ROLE_ADMIN
- manager@gmail.com → ROLE_MANAGER

Lưu ý: Password trong DB là `{noop}123`, khi đăng nhập chỉ cần nhập `123`

## Cách chạy

1. Mở SQL Server Management Studio (SSMS)
2. Kết nối đến SQL Server
3. Mở file `Lab2DB_Schema.sql`
4. Chạy script (F5)
5. Kiểm tra database đã được tạo thành công

## Lưu ý

- Password lưu dạng plain text với prefix `{noop}` (yêu cầu của Spring Security)
- Prefix `{noop}` báo cho Spring Security biết password không được mã hóa
- Cascade Delete: Xóa User sẽ tự động xóa các UserRoles liên quan
- Index được tạo trên các foreign key để tối ưu hiệu suất query
