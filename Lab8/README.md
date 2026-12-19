# SOF3022 · PS48552 · Lab8

JDK 17. Bật Docker Desktop, chạy `docker start sqlserver` và dùng DBeaver chạy `sql/01_Labs_6_7_8.sql` trên SQL Server localhost:1433 nếu chưa tạo bảng. Script lấy mật khẩu sa từ container sqlserver hoặc biến DB_PASSWORD.
Tài khoản thử cục bộ admin, staff, user dùng 123456 khi mới tạo. Đặt MAIL_USERNAME và MAIL_PASSWORD qua biến môi trường nếu cần gửi thư.

Mở Terminal tại thư mục chứa pom.xml và chạy `bash start.sh`. Script tự khôi phục .mvn nếu thiếu khi tải qua trình duyệt.

Mở http://localhost:8080/lab8 . Dừng bằng Ctrl+C trước khi chạy bài khác.
