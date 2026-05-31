-- Cleanup bảng orders - xóa cột trùng lặp
-- File migration để sửa cấu trúc bảng orders

-- Bước 1: Xóa các cột trùng lặp
ALTER TABLE `orders` DROP COLUMN `order_date`;
ALTER TABLE `orders` DROP COLUMN `total_amount`;

-- Verify: Kiểm tra cấu trúc bảng sau khi sửa
-- DESCRIBE orders;
