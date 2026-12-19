IF DB_ID(N'CareerPathBooking') IS NULL CREATE DATABASE CareerPathBooking;
GO
USE CareerPathBooking;
GO
IF OBJECT_ID('dbo.ConsultationCategories','U') IS NULL
CREATE TABLE dbo.ConsultationCategories(Id NVARCHAR(20) PRIMARY KEY, Name NVARCHAR(100) NOT NULL);
GO
IF OBJECT_ID('dbo.Consultants','U') IS NULL
CREATE TABLE dbo.Consultants(Id INT IDENTITY PRIMARY KEY, FullName NVARCHAR(100) NOT NULL, Email NVARCHAR(100) NOT NULL UNIQUE, Specialty NVARCHAR(100) NOT NULL, Active BIT NOT NULL);
GO
IF OBJECT_ID('dbo.ConsultationPackages','U') IS NULL
CREATE TABLE dbo.ConsultationPackages(Id INT IDENTITY PRIMARY KEY, Name NVARCHAR(150) NOT NULL, Image NVARCHAR(255) NOT NULL, Price DECIMAL(18,2) NOT NULL CHECK(Price>=0), Duration INT NOT NULL CHECK(Duration>0), Description NVARCHAR(500) NOT NULL, Active BIT NOT NULL, CategoryId NVARCHAR(20) NOT NULL REFERENCES dbo.ConsultationCategories(Id));
GO
IF OBJECT_ID('dbo.Accounts','U') IS NULL
CREATE TABLE dbo.Accounts(Username NVARCHAR(50) PRIMARY KEY, Password NVARCHAR(100) NOT NULL, Fullname NVARCHAR(100) NOT NULL, Email NVARCHAR(100) NOT NULL UNIQUE, Role NVARCHAR(20) NOT NULL CHECK(Role IN ('ADMIN','CONSULTANT','STUDENT')), Active BIT NOT NULL, ConsultantId INT NULL REFERENCES dbo.Consultants(Id));
GO
IF OBJECT_ID('dbo.Bookings','U') IS NULL
CREATE TABLE dbo.Bookings(Id BIGINT IDENTITY PRIMARY KEY, Username NVARCHAR(50) NOT NULL REFERENCES dbo.Accounts(Username), BookingDate DATE NOT NULL, Status NVARCHAR(30) NOT NULL CHECK(Status IN ('NEW','CONFIRMED','DONE','CANCELLED')), Note NVARCHAR(255));
GO
IF OBJECT_ID('dbo.BookingDetails','U') IS NULL
CREATE TABLE dbo.BookingDetails(Id BIGINT IDENTITY PRIMARY KEY, BookingId BIGINT NOT NULL REFERENCES dbo.Bookings(Id), PackageId INT NOT NULL REFERENCES dbo.ConsultationPackages(Id), ConsultantId INT NOT NULL REFERENCES dbo.Consultants(Id), Price DECIMAL(18,2) NOT NULL CHECK(Price>=0), PreferredDate DATE NOT NULL, PreferredTime NVARCHAR(20) NOT NULL, Paid BIT NOT NULL DEFAULT 0);
GO
IF NOT EXISTS(SELECT 1 FROM dbo.ConsultationCategories)
INSERT dbo.ConsultationCategories VALUES (N'STUDY',N'Tư vấn học tập'),(N'CAREER',N'Định hướng nghề nghiệp'),(N'CV',N'CV & phỏng vấn'),(N'IT',N'Chuyên ngành IT');
IF NOT EXISTS(SELECT 1 FROM dbo.Consultants)
INSERT dbo.Consultants(FullName,Email,Specialty,Active) VALUES
(N'Nguyễn Minh Tuấn',N'tuan@example.invalid',N'Java Backend',1),
(N'Trần Thu Hương',N'huong@example.invalid',N'CV & phỏng vấn',1),
(N'Lê Hoàng Nam',N'nam@example.invalid',N'Kỹ năng học tập',1);
IF NOT EXISTS(SELECT 1 FROM dbo.ConsultationPackages)
INSERT dbo.ConsultationPackages(Name,Image,Price,Duration,Description,Active,CategoryId) VALUES
(N'Tư vấn lộ trình học kỳ',N'pkg-study.svg',199000,45,N'Kế hoạch học tập theo tuần.',1,N'STUDY'),
(N'Định hướng nghề nghiệp CNTT',N'pkg-career.svg',350000,60,N'Chọn định hướng nghề nghiệp.',1,N'CAREER'),
(N'Review CV & Mock Interview',N'pkg-cv.svg',450000,60,N'Chuẩn bị hồ sơ thực tập.',1,N'CV'),
(N'Lộ trình Java Spring Boot',N'pkg-it.svg',550000,60,N'Xây dựng portfolio Java.',1,N'IT'),
(N'Tư vấn đồ án',N'pkg-study.svg',280000,60,N'Chuẩn bị bảo vệ dự án.',1,N'STUDY'),
(N'Phỏng vấn Java Intern',N'pkg-cv.svg',600000,60,N'Luyện phỏng vấn chuyên sâu.',1,N'CV'),
(N'Lộ trình QA',N'pkg-career.svg',220000,45,N'Tìm hiểu nghề kiểm thử.',1,N'CAREER'),
(N'Lộ trình Fullstack',N'pkg-it.svg',490000,60,N'Kế hoạch phát triển web.',1,N'IT');
GO
-- Tài khoản mẫu BCrypt được tạo ở lần chạy đầu khi đặt ASM_DEMO_PASSWORD.

-- Bổ sung thông tin liên hệ của form ASM 1 cho cả database cũ và mới.
IF COL_LENGTH('dbo.Bookings','ContactName') IS NULL ALTER TABLE dbo.Bookings ADD ContactName NVARCHAR(100) NULL;
IF COL_LENGTH('dbo.Bookings','ContactEmail') IS NULL ALTER TABLE dbo.Bookings ADD ContactEmail NVARCHAR(254) NULL;
IF COL_LENGTH('dbo.Bookings','Phone') IS NULL ALTER TABLE dbo.Bookings ADD Phone NVARCHAR(11) NULL;
IF COL_LENGTH('dbo.Bookings','Attachment') IS NULL ALTER TABLE dbo.Bookings ADD Attachment VARBINARY(MAX) NULL;
GO
