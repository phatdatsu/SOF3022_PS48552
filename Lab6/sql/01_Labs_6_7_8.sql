IF DB_ID(N'SOF3022_Workshop') IS NULL
    CREATE DATABASE SOF3022_Workshop;
GO
USE SOF3022_Workshop;
GO
IF OBJECT_ID('dbo.Workshops','U') IS NULL
CREATE TABLE dbo.Workshops (
    WorkshopId BIGINT IDENTITY PRIMARY KEY,
    Title NVARCHAR(200) NOT NULL,
    Topic NVARCHAR(200) NOT NULL,
    Fee DECIMAL(18,2) NOT NULL CHECK (Fee >= 0),
    EventDate DATE NOT NULL,
    Capacity INT NOT NULL CHECK (Capacity > 0)
);
GO
IF OBJECT_ID('dbo.Registrations','U') IS NULL
CREATE TABLE dbo.Registrations (
    RegistrationId BIGINT IDENTITY PRIMARY KEY,
    StudentName NVARCHAR(200) NOT NULL,
    Email NVARCHAR(255) NOT NULL,
    Phone NVARCHAR(30) NOT NULL,
    RegisteredDate DATE NOT NULL,
    Paid BIT NOT NULL DEFAULT 0,
    WorkshopId BIGINT NOT NULL REFERENCES dbo.Workshops(WorkshopId)
);
GO
IF OBJECT_ID('dbo.Accounts','U') IS NULL
CREATE TABLE dbo.Accounts (
    AccountId BIGINT IDENTITY PRIMARY KEY,
    Username NVARCHAR(100) NOT NULL UNIQUE,
    Password NVARCHAR(255) NOT NULL,
    Fullname NVARCHAR(150),
    Role NVARCHAR(20) NOT NULL CHECK (Role IN ('ADMIN','STAFF','USER'))
);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Workshops)
BEGIN
 INSERT dbo.Workshops(Title,Topic,Fee,EventDate,Capacity) VALUES
 (N'Spring Boot cơ bản',N'Java',150000,DATEADD(day,7,CAST(GETDATE() AS date)),30),
 (N'JPA nâng cao',N'Java',200000,DATEADD(day,10,CAST(GETDATE() AS date)),25),
 (N'SQL Server và DBeaver',N'Database',120000,DATEADD(day,14,CAST(GETDATE() AS date)),30),
 (N'Thymeleaf MVC',N'Web',100000,DATEADD(day,20,CAST(GETDATE() AS date)),35),
 (N'Git và GitHub',N'Tools',0,DATEADD(day,25,CAST(GETDATE() AS date)),40),
 (N'REST API',N'Java',250000,DATEADD(day,30,CAST(GETDATE() AS date)),20),
 (N'Workshop đã tổ chức',N'Web',90000,DATEADD(day,-5,CAST(GETDATE() AS date)),25);
 INSERT dbo.Registrations(StudentName,Email,Phone,RegisteredDate,Paid,WorkshopId)
 SELECT TOP(1) N'Sinh viên mẫu',N'student@example.invalid',N'0900000000',CAST(GETDATE() AS date),1,WorkshopId FROM dbo.Workshops ORDER BY WorkshopId;
END
GO
