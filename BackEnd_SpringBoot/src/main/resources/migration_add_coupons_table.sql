-- Migration: tạo bảng coupons
-- Chạy script này 1 lần trước khi khởi động lại backend.
-- Nếu dùng ddl-auto=update, Hibernate sẽ tự tạo bảng này (không cần script).

CREATE TABLE IF NOT EXISTS `coupons` (
    `CouponID`      INT NOT NULL AUTO_INCREMENT,
    `code`          VARCHAR(50) NOT NULL UNIQUE,
    `discountType`  ENUM('PERCENT','FIXED') NOT NULL,
    `discountValue` DECIMAL(10,2) NOT NULL,
    `maxUses`       INT DEFAULT NULL COMMENT 'NULL = không giới hạn',
    `usedCount`     INT NOT NULL DEFAULT 0,
    `expiresAt`     DATETIME DEFAULT NULL COMMENT 'NULL = không hết hạn',
    `isActive`      TINYINT(1) NOT NULL DEFAULT 1,
    `createdAt`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`CouponID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dữ liệu mẫu
INSERT IGNORE INTO `coupons` (`code`, `discountType`, `discountValue`, `maxUses`, `usedCount`, `isActive`)
VALUES
    ('WELCOME10', 'PERCENT', 10.00, 100, 0, 1),
    ('SAVE50K',   'FIXED',   50000, 50,  0, 1),
    ('VIP20',     'PERCENT', 20.00, NULL, 0, 1);
