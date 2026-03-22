-- =============================================
-- Database: Lab2DB
-- Spring Boot Security - User Management System
-- Chuẩn hóa: 3NF (Third Normal Form)
-- =============================================

USE master;
GO

-- Drop database if exists
IF EXISTS (SELECT name FROM sys.databases WHERE name = 'Lab2DB')
BEGIN
    ALTER DATABASE Lab2DB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE Lab2DB;
END
GO

-- Create database
CREATE DATABASE Lab2DB;
GO

USE Lab2DB;
GO

-- =============================================
-- Table: Users
-- Lưu thông tin người dùng
-- =============================================
CREATE TABLE Users (
    username NVARCHAR(50) PRIMARY KEY,
    password NVARCHAR(255) NOT NULL,
    enabled BIT NOT NULL DEFAULT 1,
    CONSTRAINT CK_Users_Username CHECK (LEN(username) > 0),
    CONSTRAINT CK_Users_Password CHECK (LEN(password) > 0)
);
GO

-- =============================================
-- Table: Roles
-- Lưu danh sách các vai trò trong hệ thống
-- =============================================
CREATE TABLE Roles (
    id NVARCHAR(50) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL UNIQUE,
    CONSTRAINT CK_Roles_Id CHECK (LEN(id) > 0),
    CONSTRAINT CK_Roles_Name CHECK (LEN(name) > 0)
);
GO

-- =============================================
-- Table: UserRoles
-- Bảng trung gian - Quan hệ nhiều-nhiều giữa Users và Roles
-- =============================================
CREATE TABLE UserRoles (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL,
    role_id NVARCHAR(50) NOT NULL,
    CONSTRAINT FK_UserRoles_Users FOREIGN KEY (username) 
        REFERENCES Users(username) ON DELETE CASCADE,
    CONSTRAINT FK_UserRoles_Roles FOREIGN KEY (role_id) 
        REFERENCES Roles(id) ON DELETE CASCADE,
    CONSTRAINT UQ_UserRoles_Username_RoleId UNIQUE (username, role_id)
);
GO

-- =============================================
-- Indexes for Performance
-- =============================================
CREATE INDEX IX_UserRoles_Username ON UserRoles(username);
CREATE INDEX IX_UserRoles_RoleId ON UserRoles(role_id);
GO

-- =============================================
-- Insert Sample Roles
-- =============================================
INSERT INTO Roles (id, name) VALUES 
    ('ROLE_USER', 'User'),
    ('ROLE_ADMIN', 'Administrator'),
    ('ROLE_MANAGER', 'Manager');
GO

-- =============================================
-- Insert Sample Users
-- Password: 123 (plain text with {noop} prefix for Spring Security)
-- =============================================
INSERT INTO Users (username, password, enabled) VALUES 
    ('user@gmail.com', '{noop}123', 1),
    ('admin@gmail.com', '{noop}123', 1),
    ('both@gmail.com', '{noop}123', 1),
    ('manager@gmail.com', '{noop}123', 1);
GO

-- =============================================
-- Assign Roles to Users
-- =============================================
INSERT INTO UserRoles (username, role_id) VALUES 
    ('user@gmail.com', 'ROLE_USER'),
    ('admin@gmail.com', 'ROLE_ADMIN'),
    ('both@gmail.com', 'ROLE_USER'),
    ('both@gmail.com', 'ROLE_ADMIN'),
    ('manager@gmail.com', 'ROLE_MANAGER');
GO

-- =============================================
-- Verification Queries
-- =============================================
PRINT 'Database Lab2DB created successfully!';
PRINT '';
PRINT 'Summary:';
SELECT 'Users' AS TableName, COUNT(*) AS RecordCount FROM Users
UNION ALL
SELECT 'Roles', COUNT(*) FROM Roles
UNION ALL
SELECT 'UserRoles', COUNT(*) FROM UserRoles;
GO
