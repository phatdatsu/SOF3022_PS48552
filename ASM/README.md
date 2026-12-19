# SOF3022 · PS48552 · ASM

JDK 17. Bật Docker Desktop, chạy `docker start sqlserver` và dùng DBeaver chạy `database.sql` trên SQL Server localhost:1433 nếu chưa tạo bảng. Script lấy mật khẩu sa từ container sqlserver hoặc biến DB_PASSWORD.
Nhập mật khẩu demo từ 8 ký tự để tạo admin, consultant và student nếu chưa có.

Mở Terminal tại thư mục chứa pom.xml và chạy `bash start.sh`. Script tự khôi phục .mvn nếu thiếu khi tải qua trình duyệt.

Mở http://localhost:8080/ . Dừng bằng Ctrl+C trước khi chạy bài khác.
