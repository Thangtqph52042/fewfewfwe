-- Script SQL để thêm cột ImageUrl vào bảng Product
-- Database: Chatt
-- Bảng: Product

USE Chatt;
GO

-- Kiểm tra xem cột ImageUrl đã tồn tại chưa
IF NOT EXISTS (
    SELECT 1 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_NAME = 'Product' 
    AND COLUMN_NAME = 'ImageUrl'
)
BEGIN
    -- Thêm cột ImageUrl vào bảng Product
    ALTER TABLE Product
    ADD ImageUrl NVARCHAR(500) NULL;
    
    PRINT 'Đã thêm cột ImageUrl vào bảng Product thành công!';
END
ELSE
BEGIN
    PRINT 'Cột ImageUrl đã tồn tại trong bảng Product.';
END
GO

